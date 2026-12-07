package com.nhom4.hotel.servlet;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.nhom4.hotel.dao.NguoiDungDAO;
import com.nhom4.hotel.entity.NguoiDung;
import com.nhom4.hotel.util.AuthUtil;
import com.nhom4.hotel.util.OAuthConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

public class GoogleOAuthServlet extends HttpServlet {
    private final NguoiDungDAO dao = new NguoiDungDAO();
    private final HttpClient http = HttpClient.newHttpClient();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/oauth/google".equals(req.getServletPath())) {
            start(req, resp);
        } else if ("/oauth/google/callback".equals(req.getServletPath())) {
            callback(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void start(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            OAuthConfig.requireGoogle();
            String state = randomState();
            req.getSession().setAttribute("GOOGLE_OAUTH_STATE", state);
            String redirectUri = callbackUrl(req, "/oauth/google/callback");
            String url = "https://accounts.google.com/o/oauth2/v2/auth"
                    + "?client_id=" + enc(OAuthConfig.GOOGLE_CLIENT_ID)
                    + "&redirect_uri=" + enc(redirectUri)
                    + "&response_type=code"
                    + "&scope=" + enc("openid email profile")
                    + "&state=" + enc(state)
                    + "&prompt=select_account";
            resp.sendRedirect(url);
        } catch (Exception e) {
            sendLoginError(req, resp, e.getMessage());
        }
    }

    private void callback(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            if (req.getParameter("error") != null) {
                throw new IllegalStateException("Bạn đã hủy đăng nhập Google.");
            }
            String state = req.getParameter("state");
            String expected = (String) req.getSession().getAttribute("GOOGLE_OAUTH_STATE");
            req.getSession().removeAttribute("GOOGLE_OAUTH_STATE");
            if (state == null || expected == null || !state.equals(expected)) {
                throw new IllegalStateException("Phiên đăng nhập Google không hợp lệ. Vui lòng thử lại.");
            }
            String code = req.getParameter("code");
            if (code == null || code.isBlank()) throw new IllegalStateException("Google không trả về mã xác thực.");

            String redirectUri = callbackUrl(req, "/oauth/google/callback");
            String body = "code=" + enc(code)
                    + "&client_id=" + enc(OAuthConfig.GOOGLE_CLIENT_ID)
                    + "&client_secret=" + enc(OAuthConfig.GOOGLE_CLIENT_SECRET)
                    + "&redirect_uri=" + enc(redirectUri)
                    + "&grant_type=authorization_code";
            HttpRequest tokenReq = HttpRequest.newBuilder(URI.create("https://oauth2.googleapis.com/token"))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            HttpResponse<String> tokenRes = http.send(tokenReq, HttpResponse.BodyHandlers.ofString());
            if (tokenRes.statusCode() != 200) throw new IllegalStateException("Không thể lấy access token từ Google.");
            String token = JsonParser.parseString(tokenRes.body()).getAsJsonObject().get("access_token").getAsString();

            HttpRequest userReq = HttpRequest.newBuilder(URI.create("https://openidconnect.googleapis.com/v1/userinfo"))
                    .header("Authorization", "Bearer " + token).GET().build();
            HttpResponse<String> userRes = http.send(userReq, HttpResponse.BodyHandlers.ofString());
            if (userRes.statusCode() != 200) throw new IllegalStateException("Không thể lấy thông tin tài khoản Google.");
            JsonObject profile = JsonParser.parseString(userRes.body()).getAsJsonObject();
            String email = getString(profile, "email");
            String name = getString(profile, "name");
            boolean verified = profile.has("email_verified") && profile.get("email_verified").getAsBoolean();
            if (email == null || !verified) throw new IllegalStateException("Google không cung cấp email đã xác minh.");
            loginOrRegister(req, resp, name, email);
        } catch (Exception e) {
            e.printStackTrace();
            sendLoginError(req, resp, e.getMessage() == null ? "Đăng nhập Google thất bại." : e.getMessage());
        }
    }

    private void loginOrRegister(HttpServletRequest req, HttpServletResponse resp, String name, String email) throws IOException, ServletException {
        NguoiDung user = dao.findByEmail(email);
        if (user == null) user = dao.insertOAuthCustomer(name, email);
        if (user == null) throw new IllegalStateException("Không thể tạo tài khoản khách hàng.");
        if (!user.isTrangThai()) throw new IllegalStateException("Tài khoản này đang bị khóa.");
        req.getSession().setAttribute(AuthUtil.SESSION_USER, user);
        resp.sendRedirect(req.getContextPath() + "/home");
    }

    private void sendLoginError(HttpServletRequest req, HttpServletResponse resp, String message) throws IOException {
        req.getSession().setAttribute("oauthError", message);
        resp.sendRedirect(req.getContextPath() + "/login");
    }

    private static String getString(JsonObject o, String key) {
        return o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsString() : null;
    }
    private static String enc(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }
    private static String randomState() {
        byte[] b = new byte[32]; new SecureRandom().nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }
    private static String callbackUrl(HttpServletRequest req, String path) {
        String scheme = req.getScheme(); int port = req.getServerPort();
        boolean defaultPort = ("http".equals(scheme) && port == 80) || ("https".equals(scheme) && port == 443);
        return scheme + "://" + req.getServerName() + (defaultPort ? "" : ":" + port) + req.getContextPath() + path;
    }
}
