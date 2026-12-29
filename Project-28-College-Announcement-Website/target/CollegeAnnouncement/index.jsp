
<%@ page import="java.util.*,com.college.model.Announcement" %>

<%
List<Announcement> announcements =
    (List<Announcement>) request.getAttribute("announcements");

if (announcements == null) {
    announcements = new ArrayList<>();
}
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>CampusConnect | College Announcement Portal</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <!-- <link rel="stylesheet" href="css/style.css"> -->
     <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">
</head>

<body>

<header>
    <div class="logo">
        <span class="logo-icon">C</span>
        <span>Campus<span class="logo-highlight">Connect</span></span>
    </div>

    <nav>
        <a href="index.jsp" class="active">Home</a>
        <a href="#announcements">Announcements</a>
        <a href="login.jsp" class="admin-link">Admin Login ↗</a>
    </nav>
</header>

<section class="hero">

    <div class="hero-content">

        <span class="hero-tag">
            ✦ YOUR CAMPUS, YOUR COMMUNITY
        </span>

        <h1>
            Everything Happening<br>
            <span>On Your Campus.</span>
        </h1>

        <p>
            Stay connected with the latest college announcements,
            upcoming events and important examination notifications.
            Never miss an update that matters.
        </p>

        <a href="#announcements" class="hero-btn">
            Explore Announcements
            <span>→</span>
        </a>

    </div>

    <div class="hero-decoration">
        <div class="floating-card card-one">
            <span>📢</span>
            <div>
                <strong>Stay Updated</strong>
                <small>Campus announcements</small>
            </div>
        </div>

        <div class="floating-card card-two">
            <span>🎓</span>
            <div>
                <strong>Campus Life</strong>
                <small>Events & activities</small>
            </div>
        </div>

        <div class="hero-circle"></div>
    </div>

</section>

<main class="container" id="announcements">

    <div class="section-heading">
        <div>
            <span class="section-tag">CAMPUS UPDATES</span>
            <h2>Latest Announcements</h2>
            <p>All the important updates from your college, in one place.</p>
        </div>

        <span class="announcement-count">
            <%= announcements.size() %> Updates
        </span>
    </div>

    <div class="announcement-grid">

        <% for (Announcement a : announcements) { %>

            <div class="announcement-card">

                <div class="announcement-top">
                    <span class="category">
                        <%= escapeHtml(a.getCategory()) %>
                    </span>
                    <span class="card-icon">✦</span>
                </div>

                <h3>
                    <%= escapeHtml(a.getTitle()) %>
                </h3>

                <p>
                    <%= escapeHtml(a.getDescription()) %>
                </p>

                <div class="card-footer">
                    <div class="posted-avatar">CC</div>
                    <small>
                        Posted by
                        <strong><%= escapeHtml(a.getPostedBy()) %></strong>
                    </small>
                </div>

            </div>

        <% } %>

        <% if (announcements.isEmpty()) { %>

            <div class="empty-state">
                <div class="empty-icon">📭</div>
                <h3>No announcements yet</h3>
                <p>New college updates will appear here. Check back soon!</p>
            </div>

        <% } %>

    </div>

</main>

<footer>
    <div class="footer-logo">Campus<span>Connect</span></div>
    <p>Connecting students with everything happening on campus.</p>
    <small>© 2026 College Announcement Portal. All rights reserved.</small>
</footer>

</body>
</html>

<%!
private String escapeHtml(String value) {

    if (value == null) return "";

    return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
}
%>
