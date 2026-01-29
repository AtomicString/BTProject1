@import me.atomicstring.todo.data.Post
@import java.util.List

@param List<Post> posts

<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, user-scalable=no, initial-scale=1.0, maximum-scale=1.0, minimum-scale=1.0">
    <meta http-equiv="X-UA-Compatible" content="ie=edge">
    <title>Text Wall</title>
    <script src="https://cdn.tailwindcss.com/"></script>
</head>
<body>
    <div class="text-3xl font-bold border-b-2 border-gray-900 p-4">
        Text Wall
    </div>
    <div class="margin-auto w-7/12">
        <ul>
            @for(Post post: posts)
                <li>${post.getUsername()}: ${post.getContent()}</li>
            @endfor
        </ul>
        <div class="mt-5">
            <form action="/" method="post">
                <label for="user">User: </label>
                <input type="text" name="user", id="user">
                <br>
                <label for="content">Content: </label>
                <input type="text" name="content" id="content">
                <input type="submit" value="Post!">
            </form>
        </div>
    </div>
</body>
</html>