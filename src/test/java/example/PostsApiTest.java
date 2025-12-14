package example;

import api.http.ClientWrapper;
import api.http.ResponseWrapper;
import api.models.Post;
import utils.JsonUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class PostsApiTest {
    private ClientWrapper client;

    @BeforeClass
    public void setup() {
        client = new ClientWrapper();
    }

    @Test(description = "GET /posts/1 should return post with id=1 and status 200")
    public void getPostById() {
        ResponseWrapper<Post> resp = client.get("/posts/1", Post.class);
        Assert.assertEquals(resp.getStatusCode(), 200, "Expected 200 status");
        Assert.assertTrue(resp.getBody().isPresent(), "Body should be present");
        Post post = resp.getBody().get();
        Assert.assertEquals(post.getId().intValue(), 1);
        Assert.assertEquals(post.getUserId().intValue(), 1);
        Assert.assertNotNull(post.getTitle());
    }

    @Test(description = "POST /posts should create post and return status 201")
    public void createPost() {
        Post toCreate = new Post(1, null, "My title", "My body");
        ResponseWrapper<Post> resp = client.post("/posts", toCreate, Post.class);
        Assert.assertEquals(resp.getStatusCode(), 201);
        Assert.assertTrue(resp.getBody().isPresent());
        Post created = resp.getBody().get();
        Assert.assertNotNull(created.getId(), "Created post should have id");
        Assert.assertEquals(created.getTitle(), toCreate.getTitle());
        Assert.assertEquals(created.getBody(), toCreate.getBody());
    }

    @Test(description = "PUT /posts/1 should update and return status 200")
    public void updatePost() {
        Post update = new Post(1, 1, "Updated title", "Updated body");
        ResponseWrapper<Post> resp = client.put("/posts/1", update, Post.class);
        Assert.assertEquals(resp.getStatusCode(), 200);
        Assert.assertTrue(resp.getBody().isPresent());
        Post updated = resp.getBody().get();
        Assert.assertEquals(updated.getTitle(), "Updated title");
    }

    @Test(description = "DELETE /posts/1 should return a 200 or 204")
    public void deletePost() {
        ResponseWrapper<String> resp = client.delete("/posts/1", String.class);
        Assert.assertTrue(resp.getStatusCode() == 200 || resp.getStatusCode() == 204);
        String raw = resp.getRawBody();
    }
}