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

    <title>Admin Dashboard</title>

    <link rel="stylesheet" href="../css/style.css">

</head>

<body>

<header>

    <div class="logo">Admin Dashboard</div>

    <nav>
        <a href="../">View Website</a>
        <a href="../logout">Logout</a>
    </nav>

</header>

<div class="container">

    <h1>Manage Announcements</h1>

    <div class="form-container">

        <h2>Add Announcement</h2>

        <form action="<%=request.getContextPath()%>/admin/add"
              method="post">

            <label>Announcement Title</label>

            <input
                type="text"
                name="title"
                required
            >

            <label>Description</label>

            <textarea
                name="description"
                required
            ></textarea>

            <label>Category</label>

            <select name="category" required>

                <option value="Examination">Examination</option>

                <option value="Events">Events</option>

                <option value="Holidays">Holidays</option>

                <option value="Placements">Placements</option>

                <option value="Workshops">Workshops</option>

                <option value="General">General</option>

            </select>

            <label>Expiry Date</label>

            <input
                type="date"
                name="expiryDate"
            >

            <button type="submit">
                Publish Announcement
            </button>

        </form>

    </div>

    <h2>All Announcements</h2>

    <div class="table-container">

        <table>

            <tr>
                <th>ID</th>
                <th>Title</th>
                <th>Category</th>
                <th>Action</th>
            </tr>

            <% for (Announcement a : announcements) { %>

            <tr>

                <td><%= a.getId() %></td>

                <td><%= a.getTitle().replace("<","&lt;").replace(">","&gt;") %></td>

                <td><%= a.getCategory() %></td>

                <td>

                    <form action="<%=request.getContextPath()%>/admin/delete"
                          method="post"
                          onsubmit="return confirm('Delete announcement?')">

                        <input
                            type="hidden"
                            name="id"
                            value="<%= a.getId() %>"
                        >

                        <button class="delete-btn">
                            Delete
                        </button>

                    </form>

                </td>

            </tr>

            <% } %>

        </table>

    </div>

</div>

</body>
</html>