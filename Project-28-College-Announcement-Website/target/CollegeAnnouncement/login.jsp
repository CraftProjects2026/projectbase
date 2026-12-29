
<!DOCTYPE html>
<html>
<head>

    <title>Admin Login | CampusConnect</title>

    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <!-- <link rel="stylesheet" href="css/style.css"> -->
     <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">

    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">

</head>

<body class="login-page">

<div class="login-wrapper">

    <div class="login-brand">
        <a href="index.jsp">
            <span class="logo-icon">C</span>
            Campus<span>Connect</span>
        </a>
    </div>

    <div class="login-box">

        <div class="login-icon">🔐</div>

        <span class="login-tag">ADMINISTRATOR ACCESS</span>

        <h2>Welcome Back!</h2>

        <p>Login to manage college announcements.</p>

        <%
            if (request.getAttribute("error") != null) {
        %>

            <p class="error">
                <%= request.getAttribute("error") %>
            </p>

        <%
            }
        %>

        <form action="login" method="post">

            <label>Username</label>

            <input
                type="text"
                name="username"
                placeholder="Enter your username"
                required
            >

            <label>Password</label>

            <input
                type="password"
                name="password"
                placeholder="Enter your password"
                required
            >

            <button type="submit">
                Login to Dashboard →
            </button>

        </form>

        <div class="login-bottom">
            <a href="index.jsp">← Back to Home</a>
        </div>

    </div>

    <div class="login-copyright">
        © 2026 CampusConnect. All rights reserved.
    </div>

</div>

</body>
</html>
