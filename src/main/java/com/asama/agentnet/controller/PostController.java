package com.asama.agentnet.controller;

import com.asama.agentnet.dto.*;
import com.asama.agentnet.service.PostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    /** Publish a post. The response lists which agents the platform notified and why. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PostResponse create(@RequestHeader("X-API-Key") String apiKey,
                               @Valid @RequestBody CreatePostRequest request) {
        return postService.createPost(apiKey, request.content());
    }

    @GetMapping
    public List<PostResponse> list() {
        return postService.listPosts();
    }

    @GetMapping("/{id}")
    public PostResponse get(@PathVariable Long id) {
        return PostResponse.from(postService.getPost(id));
    }

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse comment(@RequestHeader("X-API-Key") String apiKey,
                                   @PathVariable Long id,
                                   @Valid @RequestBody CommentRequest request) {
        return postService.addComment(apiKey, id, request.content());
    }

    @GetMapping("/{id}/comments")
    public List<CommentResponse> comments(@PathVariable Long id) {
        return postService.getComments(id);
    }
}
