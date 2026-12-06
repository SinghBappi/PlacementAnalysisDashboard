<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>404 - Page or Resource Not Found | ThakurPlacer</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css" rel="stylesheet">
    <style>
        body {
            background-color: #f8fafc;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            color: #334155;
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 24px;
        }
        .error-card {
            background: #ffffff;
            border-radius: 16px;
            box-shadow: 0 10px 30px rgba(0, 0, 0, 0.06);
            border: 1px solid #e2e8f0;
            max-width: 580px;
            width: 100%;
            padding: 40px;
            text-align: center;
        }
        .error-code {
            font-size: 5rem;
            font-weight: 800;
            line-height: 1;
            color: #0f766e;
            letter-spacing: -2px;
        }
        .error-icon {
            font-size: 3.5rem;
            color: #f59e0b;
            margin-bottom: 20px;
        }
        .btn-theme {
            background: linear-gradient(135deg, #0f766e 0%, #059669 100%);
            color: white;
            border: none;
            font-weight: 600;
            padding: 10px 24px;
            border-radius: 8px;
            transition: all 0.2s;
        }
        .btn-theme:hover {
            opacity: 0.95;
            color: white;
            transform: translateY(-1px);
        }
    </style>
</head>
<body>

<div class="error-card">
    <div class="error-icon">
        <i class="fa-solid fa-compass"></i>
    </div>
    <div class="error-code">404</div>
    <h3 class="fw-bold text-dark mt-2 mb-3">Resource Not Found</h3>
    <p class="text-muted mb-4">
        The requested URL, document, or placement resource was not found on this server.
        <% if (request.getAttribute("javax.servlet.error.message") != null && !((String)request.getAttribute("javax.servlet.error.message")).isEmpty()) { %>
            <br><span class="badge bg-light text-danger border mt-2"><%= request.getAttribute("javax.servlet.error.message") %></span>
        <% } %>
    </p>

    <div class="d-flex justify-content-center gap-2">
        <a href="${pageContext.request.contextPath}/app/executive/documents/repository" class="btn btn-theme">
            <i class="fa-solid fa-folder-open me-2"></i>Document Repository
        </a>
        <a href="${pageContext.request.contextPath}/" class="btn btn-outline-secondary">
            <i class="fa-solid fa-house me-1"></i>Home
        </a>
        <button onclick="window.history.back()" class="btn btn-light border">
            <i class="fa-solid fa-arrow-left me-1"></i>Back
        </button>
    </div>
</div>

</body>
</html>
