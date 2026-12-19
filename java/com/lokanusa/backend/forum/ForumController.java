package com.lokanusa.backend.forum;

import com.lokanusa.backend.user.User;
import com.lokanusa.backend.user.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
@RequiredArgsConstructor
@RequestMapping("/forum")
public class ForumController {

    private final ForumService forumService;
    private final ForumPostRepository forumPostRepository;
    private final ForumCommentRepository forumCommentRepository;
    private final ForumCategoryRepository forumCategoryRepository;
    private final UserRepository userRepository;

    @GetMapping
    public String forumList(Model model) {

        model.addAttribute(
                "posts",
                forumService.getPrioritizedPosts()
        );
        model.addAttribute(
                "user",
                forumService.getCurrentUser()
        );

        return "forum/forum-list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {

        model.addAttribute(
                "categories",
                forumService.getCategories()
        );

        return "forum/forum-create";
    }

    @PostMapping("/create")
    public String createPost(
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam Integer categoryId,
            @RequestParam(value = "media", required = false) MultipartFile media
    ) throws IOException {

        User user =
                forumService.getCurrentUser();

        if (user == null) {
            return "redirect:/auth/login";
        }

        ForumCategory category =
                forumCategoryRepository.findById(categoryId)
                        .orElse(null);

        if (category == null) {
            return "redirect:/forum/create";
        }

        ForumPost post =
                new ForumPost();

        post.setTitle(title);
        post.setContent(content);
        post.setUser(user);
        post.setCategory(category);
        post.setCreatedAt(LocalDateTime.now());

        if (media != null && !media.isEmpty()) {

            String mediaPath =
                    saveForumMedia(media);

            String mediaType =
                    getMediaType(media);

            post.setMediaPath(mediaPath);
            post.setMediaType(mediaType);

            if ("IMAGE".equals(mediaType)) {
                post.setImagePath(mediaPath);
            }
        }

        forumPostRepository.save(post);

        return "redirect:/forum";
    }

    @GetMapping("/admin")
    public String admin(Model model) {

        User user =
                forumService.getCurrentUser();

        if (user == null || !forumService.isAdmin(user)) {

            return "redirect:/forum";
        }

        List<String> chartLabels =
                new ArrayList<>();

        List<Long> postChart =
                new ArrayList<>();

        List<Long> userChart =
                new ArrayList<>();

        List<Long> commentChart =
                new ArrayList<>();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd/MM");

        for (int i = 6; i >= 0; i--) {

            LocalDate date =
                    LocalDate.now().minusDays(i);

            chartLabels.add(
                    date.format(formatter)
            );

            postChart.add(
                    forumPostRepository.countPostByDayAgo(i)
            );

            userChart.add(
                    userRepository.countUserByDayAgo(i)
            );

            commentChart.add(
                    forumCommentRepository.countCommentByDayAgo(i)
            );
        }

        model.addAttribute("user", user);
        model.addAttribute("totalPosts", forumPostRepository.count());
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("totalComments", forumCommentRepository.count());

        model.addAttribute("chartLabels", chartLabels);
        model.addAttribute("postChart", postChart);
        model.addAttribute("userChart", userChart);
        model.addAttribute("commentChart", commentChart);

        return "forum/forum-admin";
    }
    @GetMapping("/post/{id}")
    public String forumDetail(
            @PathVariable Integer id,
            Model model
    ) {

        var currentUser =
                forumService.getCurrentUser();

        model.addAttribute(
                "post",
                forumService.getPost(id)
        );

        model.addAttribute(
                "comments",
                forumService.getComments(id)
        );

        model.addAttribute(
                "currentUser",
                currentUser
        );

        model.addAttribute(
                "user",
                currentUser
        );

        return "forum/forum-detail";
    }

    @PostMapping("/comment/delete/{id}")
    public String deleteComment(
            @PathVariable Integer id
    ) {
        Integer postId = forumService.deleteComment(id);
        if(postId == null) return "redirect:/forum";
        return "redirect:/forum/post/" + postId;
    }

    @PostMapping("/delete/{id}")
    public String deletePost(
            @PathVariable Integer id
    ) {
        forumService.deletePost(id);
        return "redirect:/forum";
    }

    @PostMapping("/post/{id}/comment")
    public String postComment(
            @PathVariable Integer id,
            @RequestParam String content,
            @RequestParam(value = "commentMedia", required = false)
            MultipartFile commentMedia
    ) throws IOException {

        ForumPost post =
                forumService.getPost(id);

        if(post == null) {
            return "redirect:/forum";
        }

        ForumComment comment =
                new ForumComment();

        comment.setContent(content);
        comment.setPost(post);
        comment.setUser(
                forumService.getCurrentUser()
        );

        if (commentMedia != null && !commentMedia.isEmpty()) {

            String mediaPath =
                    saveForumMedia(commentMedia);

            comment.setMediaPath(mediaPath);
            comment.setMediaType(
                    getMediaType(commentMedia)
            );
        }

        forumService.saveComment(comment);

        return "redirect:/forum/post/" + id;
    }

    @PostMapping("/post/{id}/like")
    public String toggleLike(
            @PathVariable Integer id
    ){
        forumService.toggleLike(id);
        return "redirect:/forum/post/" + id;
    }

    // follow feature removed

    // Support old template URLs that used /forum/{id}
    @GetMapping("/{id}")
    public String forumDetailAlternate(
            @PathVariable Integer id,
            Model model
    ){
        return forumDetail(id, model);
    }

    @GetMapping("/edit/{id}")
    public String editForm(
            @PathVariable Integer id,
            Model model
    ){

        model.addAttribute("post", forumService.getPost(id));
        model.addAttribute("categories", forumService.getCategories());

        return "forum/forum-edit";
    }

    @PostMapping("/edit/{id}")
    public String saveEdit(
            @PathVariable Integer id,
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam Integer categoryId
    ){

        ForumPost post = forumService.getPost(id);

        if(post == null) return "redirect:/forum";

        ForumCategory category = forumService.getCategory(categoryId);

        if(category == null) return "redirect:/forum/edit/" + id;

        post.setTitle(title);
        post.setContent(content);
        post.setCategory(category);

        forumService.savePost(post);

        return "redirect:/forum/post/" + id;
    }

    // ===== FITUR ROLE-BASED =====

    // --- EXPERT FEATURES ---
    /**
     * Mark comment sebagai Verified Answer (hanya EXPERT)
     */
    @PostMapping("/comment/{id}/mark-verified")
    public String markCommentAsVerified(
            @PathVariable Integer id
    ) {
        forumService.markCommentAsVerified(id);
        
        // Cari post dari comment ini
        return "redirect:/forum/post/" + 
               forumService.getComments(Integer.MAX_VALUE)
                       .stream()
                       .filter(c -> c.getId().equals(id))
                       .findFirst()
                       .map(c -> c.getPost().getId())
                       .orElse(1);
    }

    /**
     * Unmark comment dari Verified Answer (hanya EXPERT)
     */
    @PostMapping("/comment/{id}/unmark-verified")
    public String unmarkCommentAsVerified(
            @PathVariable Integer id
    ) {
        forumService.unmarkCommentAsVerified(id);
        return "redirect:/forum";
    }

    /**
     * Filter posts dari EXPERT
     */
    @GetMapping("/expert-posts")
    public String expertPosts(Model model) {
        model.addAttribute("posts", forumService.getExpertPosts());
        model.addAttribute("title", "Posts dari EXPERT");
        return "forum/forum-list";
    }

    // --- ADMIN FEATURES ---
    /**
     * Delete post karena melanggar (hanya ADMIN)
     */
    @PostMapping("/admin/delete/{id}")
    public String deletePostAsAdmin(
            @PathVariable Integer id
    ) {
        forumService.deletePostAsAdmin(id);
        return "redirect:/forum/admin";
    }

    /**
     * Admin page untuk manage kategori
     */
    @GetMapping("/admin/categories")
    public String adminCategories(Model model) {
        var currentUser = forumService.getCurrentUser();
        if (currentUser == null || !forumService.isAdmin(currentUser)) {
            return "redirect:/forum";
        }

        model.addAttribute("categories", forumService.getCategories());
        return "forum/forum-admin-categories";
    }

    /**
     * Admin page untuk manage users
     */
    @GetMapping("/admin/users")
    public String adminUsers(Model model) {
        var currentUser = forumService.getCurrentUser();
        if (currentUser == null || !forumService.isAdmin(currentUser)) {
            return "redirect:/forum";
        }

        model.addAttribute("users", forumService.getAllUsers());
        return "forum/forum-admin-users";
    }

    @PostMapping("/admin/user/{id}/block")
    public String blockUser(
            @PathVariable Integer id
    ) {
        forumService.blockUser(id);
        return "redirect:/forum/admin/users";
    }

    @PostMapping("/admin/user/{id}/unblock")
    public String unblockUser(
            @PathVariable Integer id
    ) {
        forumService.unblockUser(id);
        return "redirect:/forum/admin/users";
    }

    /**
     * Save/Update kategori
     */
    @PostMapping("/admin/category/save")
    public String saveCategory(
            @RequestParam(required = false) Integer id,
            @RequestParam String name,
            @RequestParam(required = false, defaultValue = "") String description
    ) {
        ForumCategory category = id != null ? 
                forumService.getCategory(id) : 
                new ForumCategory();

        if (category == null) {
            category = new ForumCategory();
        }

        category.setName(name);
        category.setDescription(description.isEmpty() ? null : description);
        
        forumService.saveCategory(category);
        return "redirect:/forum/admin/categories";
    }

    /**
     * Delete kategori
     */
    @PostMapping("/admin/category/delete/{id}")
    public String deleteCategory(
            @PathVariable Integer id
    ) {
        forumService.deleteCategory(id);
        return "redirect:/forum/admin/categories";
    }

    /**
     * Admin page untuk manage posts
     */
    @GetMapping("/admin/posts")
    public String adminPosts(Model model) {
        var currentUser = forumService.getCurrentUser();
        if (currentUser == null || !forumService.isAdmin(currentUser)) {
            return "redirect:/forum";
        }

        model.addAttribute("posts", forumService.getAllPosts());
        return "forum/forum-admin-posts";
    }

    private String saveForumMedia(
            MultipartFile file
    ) throws IOException {

        Files.createDirectories(
                Paths.get(
                        "uploads",
                        "forum"
                )
        );

        String originalName =
                file.getOriginalFilename();

        if (originalName == null) {
            originalName = "media";
        }

        String cleanName =
                originalName.replaceAll(
                        "[^a-zA-Z0-9._-]",
                        "_"
                );

        String fileName =
                UUID.randomUUID()
                        + "_"
                        + cleanName;

        Path path =
                Paths.get(
                        "uploads",
                        "forum",
                        fileName
                );

        Files.copy(
                file.getInputStream(),
                path
        );

        return "/uploads/forum/" + fileName;
    }

    private String getMediaType(
            MultipartFile file
    ) {

        String contentType =
                file.getContentType();

        if (contentType == null) {
            return "FILE";
        }

        if (contentType.startsWith("image")) {
            return "IMAGE";
        }

        if (contentType.startsWith("video")) {
            return "VIDEO";
        }

        if (contentType.startsWith("audio")) {
            return "AUDIO";
        }

        return "FILE";
    }



}

