$('#registerForm').on('submit', function(e) {
    e.preventDefault();
    const data = {
        username: $('#username').val(),
        password: $('#password').val(),
        surname: $('#surname').val(),
        email: $('#email').val(),
        age: $('#age').val(),
        genre: $('#genre').val(),
        zone: $('#zone').val(),
        picture: $('#picture').val()
    };

    $.ajax({
        url: '/users',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(data),
        success: function(response) {
            $('#registerMessage').html('<div class="text-success">Registro exitoso</div>');
            setTimeout(() => {
                window.location.href = '/login';
            }, 1500);
        },
        error: function(xhr) {
            $('#registerMessage').html('<div class="text-danger">Error: ' + xhr.responseText + '</div>');
        }
    });
});