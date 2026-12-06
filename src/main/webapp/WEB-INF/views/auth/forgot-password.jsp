<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ThakurPlacer - Forgot Password</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css" rel="stylesheet">
    <style>
        body { background-color: #f8f9fa; min-height: 100vh; display: flex; align-items: center; }
        .card { border: none; border-radius: 1rem; box-shadow: 0 0.5rem 1rem rgba(0,0,0,0.15); }
        .card-header { background: linear-gradient(135deg, #fd7e14 0%, #e86c00 100%); color: white; border-radius: 1rem 1rem 0 0; padding: 2rem; }
        .form-control:focus { border-color: #fd7e14; box-shadow: 0 0 0 0.25rem rgba(253,126,20,0.25); }
    </style>
</head>
<body>
<div class="container">
    <div class="row justify-content-center">
        <div class="col-md-6 col-lg-4">
            <div class="card">
                <div class="card-header text-center">
                    <i class="bi bi-key-fill" style="font-size: 3rem;"></i>
                    <h3 class="mt-3 mb-0">ThakurPlacer</h3>
                    <p class="mb-0 opacity-75">Password Recovery</p>
                </div>
                <div class="card-body p-4">
                    <h5 class="card-title text-center mb-4">Forgot Password</h5>
                    <p class="text-center text-muted mb-4">Enter your registered email address to receive a password reset link.</p>

                    <% if (request.getAttribute("error") != null) { %>
                        <div class="alert alert-danger alert-dismissible fade show" role="alert">
                            <i class="bi bi-exclamation-triangle-fill me-2"></i>
                            <%= request.getAttribute("error") %>
                            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                        </div>
                    <% } %>

                    <% if (request.getAttribute("success") != null) { %>
                        <div class="alert alert-success alert-dismissible fade show" role="alert">
                            <i class="bi bi-check-circle-fill me-2"></i>
                            <%= request.getAttribute("success") %>
                            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                        </div>
                    <% } %>

                    <form method="POST" action="<%= request.getContextPath() %>/auth/forgot-password">
                        <div class="mb-3">
                            <label for="email" class="form-label">Email Address</label>
                            <div class="input-group">
                                <span class="input-group-text"><i class="bi bi-envelope"></i></span>
                                <input type="email" class="form-control" id="email" name="email" placeholder="Enter your registered email" required autocomplete="email">
                            </div>
                        </div>
                        <div class="d-grid">
                            <button type="submit" class="btn btn-warning btn-lg text-dark">
                                <i class="bi bi-send-fill me-2"></i>Send Reset Link
                            </button>
                        </div>
                    </form>

                    <% if (request.getAttribute("resetLink") != null) { %>
                        <div class="mt-3 p-3 bg-light rounded">
                            <small class="text-muted d-block mb-1"><strong>Development Mode:</strong> Reset link (normally sent via email):</small>
                            <a href="<%= request.getAttribute("resetLink") %>" class="text-break"><%= request.getAttribute("resetLink") %></a>
                        </div>
                    <% } %>

                    <div class="text-center mt-3">
                        <a href="<%= request.getContextPath() %>/auth/login" class="text-decoration-none"><i class="bi bi-arrow-left me-1"></i>Back to Login</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>