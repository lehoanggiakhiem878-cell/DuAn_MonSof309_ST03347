package com.nhom4.hotel.servlet;

import com.google.gson.JsonArray;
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

public class GitHubOAuthServlet extends HttpServlet {
    private final NguoiDungDAO dao = new NguoiDungDAO();
    private final HttpClient http = HttpClient.newHttpClient();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/oauth/github".equals(req.getServletPath())) start(req, resp);
        else if ("/oauth/github/callback".equals(req.getServletPath())) callback(req, resp);
        else resp.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    private void start(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            OAuthConfig.requireGitHub();
            String state = randomState();
            req.getSession().setAttribute("GITHUB_OAUTH_STATE", state);
            String redirectUri = callbackUrl(req, "/oauth/github/callback");
            String url = "https://github.com/login/oauth/authorize"
                    + "?client_id=" + enc(OAuthConfig.GITHUB_CLIENT_ID)
                    + "&redirect_uri=" + enc(redirectUri)
                    + "&scope=" + enc("read:user user:email")
                    + "&state=" + enc(state);
            resp.sendRedirect(url);
        } catch (Exception e) {
            sendLoginError(req, resp, e.getMessage());
        }
    }

    private void callback(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            if (req.getParameter("error") != null) throw new IllegalStateException("Bạn đã hủy đăng nhập GitHub.");
            String state = req.getParameter("state");
            String expected = (String) req.getSession().getAttribute("GITHUB_OAUTH_STATE");
            req.getSession().removeAttribute("GITHUB_OAUTH_STATE");
            if (state == null || expected == null || !state.equals(expected)) throw new IllegalStateException("Phiên đăng nhập GitHub không hợp lệ. Vui lòng thử lại.");
            String code = req.getParameter("code");
            if (code == null || code.isBlank()) throw new IllegalStateException("GitHub không trả về mã xác thực.");

            String redirectUri = callbackUrl(req, "/oauth/github/callback");
            String body = "client_id=" + enc(OAuthConfig.GITHUB_CLIENT_ID)
                    + "&client_secret=" + enc(OAuthConfig.GITHUB_CLIENT_SECRET)
                    + "&code=" + enc(code) + "&redirect_uri=" + enc(redirectUri);
            HttpRequest tokenReq = HttpRequest.newBuilder(URI.create("https://github.com/login/oauth/access_token"))
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            HttpResponse<String> tokenRes = http.send(tokenReq, HttpResponse.BodyHandlers.ofString());
            JsonObject tokenJson = JsonParser.parseString(tokenRes.body()).getAsJsonObject();
            if (!tokenJson.has("access_token")) throw new IllegalStateException("Không thể lấy access token từ GitHub.");
            String token = tokenJson.get("access_token").getAsString();

            JsonObject profile = getObject("https://api.github.com/user", token);
            String name = getString(profile, "name");
            if (name == null || name.isBlank()) name = getString(profile, "login");
            String email = getString(profile, "email");
            if (email == null || email.isBlank()) email = getPrimaryVerifiedEmail(token);
            if (email == null || email.isBlank()) throw new IllegalStateException("Không lấy được email đã xác minh từ GitHub.");

            NguoiDung user = dao.findByEmail(email);
            if (user == null) user = dao.insertOAuthCustomer(name, email);
            if (user == null) throw new IllegalStateException("Không thể tạo tài khoản khách hàng.");
            if (!user.isTrangThai()) throw new IllegalStateException("Tài khoản này đang bị khóa.");
            req.getSession().setAttribute(AuthUtil.SESSION_USER, user);
            resp.sendRedirect(req.getContextPath() + "/home");
        } catch (Exception e) {
            e.printStackTrace();
            sendLoginError(req, resp, e.getMessage() == null ? "Đăng nhập GitHub thất bại." : e.getMessage());
        }
    }

    private JsonObject getObject(String url, String token) throws Exception {
        HttpResponse<String> res = http.send(apiRequest(url, token), HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) throw new IllegalStateException("GitHub API trả về lỗi " + res.statusCode());
        return JsonParser.parseString(res.body()).getAsJsonObject();
    }

    private String getPrimaryVerifiedEmail(String token) throws Exception {
        HttpResponse<String> res = http.send(apiRequest("https://api.github.com/user/emails", token), HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) return null;
        JsonArray arr = JsonParser.parseString(res.body()).getAsJsonArray();
        String verifiedFallback = null;
        for (var el : arr) {
            JsonObject e = el.getAsJsonObject();
            boolean verified = e.has("verified") && e.get("verified").getAsBoolean();
            boolean primary = e.has("primary") && e.get("primary").getAsBoolean();
            if (verified && verifiedFallback == null) verifiedFallback = getString(e, "email");
            if (verified && primary) return getString(e, "email");
        }
        return verifiedFallback;
    }

    private HttpRequest apiRequest(String url, String token) {
        return HttpRequest.newBuilder(URI.create(url))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28").GET().build();
    }
    private void sendLoginError(HttpServletRequest req, HttpServletResponse resp, String message) throws IOException {
        req.getSession().setAttribute("oauthError", message);
        resp.sendRedirect(req.getContextPath() + "/login");
    }
    private static String getString(JsonObject o, String key) { return o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsString() : null; }
    private static String enc(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }
    private static String randomState() { byte[] b = new byte[32]; new SecureRandom().nextBytes(b); return Base64.getUrlEncoder().withoutPadding().encodeToString(b); }
    private static String callbackUrl(HttpServletRequest req, String path) {
        String scheme = req.getScheme(); int port = req.getServerPort();
        boolean defaultPort = ("http".equals(scheme) && port == 80) || ("https".equals(scheme) && port == 443);
        return scheme + "://" + req.getServerName() + (defaultPort ? "" : ":" + port) + req.getContextPath() + path;
    }
}
