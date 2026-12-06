<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ThakurPlacer - Access Denied</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css" rel="stylesheet">
    <style>
        body { background-color: #f8f9fa; min-height: 100vh; display: flex; align-items: center; }
        .card { border: none; border-radius: 1rem; box-shadow: 0 0.5rem 1rem rgba(0,0,0,0.15); }
        .card-header { background: linear-gradient(135deg, #dc3545 0%, #bb2d3b 100%); color: white; border-radius: 1rem 1rem 0 0; padding: 3rem; }
    </style>
</head>
<body>
<div class="container">
    <div class="row justify-content-center">
        <div class="col-md-6 col-lg-4">
            <div class="card text-center">
                <div class="card-header">
                    <i class="bi bi-shield-exclamation" style="font-size: 4rem;"></i>
                    <h2 class="mt-3 mb-0">Access Denied</h2>
                </div>
                <div class="card-body p-5">
                    <h4 class="mb-3">You don't have permission to access this resource.</h4>
                    <p class="text-muted mb-4">
                        <% if (request.getAttribute("error") != null) { %>
                            <%= request.getAttribute("error") %>
                        <% } else { %>
                            Your account does not have the required role or permission to view this page.
                        <% } %>
                    </p>
                    <div class="d-grid gap-2">
                        <a href="<%= request.getContextPath() %>/auth/logout" class="btn btn-outline-danger btn-lg">
                            <i class="bi bi-box-arrow-right me-2"></i>Logout
                        </a>
                        <a href="javascript:history.back()" class="btn btn-outline-secondary btn-lg">
                            <i class="bi bi-arrow-left me-2"></i>Go Back
                        </a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>