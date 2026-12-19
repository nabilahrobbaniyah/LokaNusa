package com.lokanusa.backend.forum;

import com.lokanusa.backend.user.User;
import com.lokanusa.backend.user.UserRole;
import com.lokanusa.backend.user.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ForumService {

    private final ForumPostRepository postRepository;
    private final ForumCommentRepository commentRepository;
    private final ForumCategoryRepository categoryRepository;
    private final ForumLikeRepository likeRepository;
    private final UserService userService;
    private final HttpSession session;

    public List<ForumPost> getAllPosts() {
        return postRepository.findAllByOrderByCreatedAtDesc();
    }

    public ForumPost getPost(Integer id) {
        return postRepository.findById(id).orElse(null);
    }

    public List<ForumComment> getComments(Integer postId) {
        return commentRepository
                .findByPostIdOrderByCreatedAtAsc(postId);
    }

    public List<ForumCategory> getCategories() {
        return categoryRepository.findAll();
    }

    public ForumCategory getCategory(Integer id) {
        return categoryRepository
                .findById(id)
                .orElse(null);
    }

    public ForumPost savePost(ForumPost post) {

        if(post.getCreatedAt() == null){
            post.setCreatedAt(LocalDateTime.now());
        }

        if(post.getLikesCount() == null){
            post.setLikesCount(0);
        }

        if(post.getCommentsCount() == null){
            post.setCommentsCount(0);
        }

        if(post.getPinned() == null){
            post.setPinned(false);
        }

        if(post.getLocked() == null){
            post.setLocked(false);
        }

        return postRepository.save(post);
    }

    // --- extra helper methods for controller/templates ---

    @Transactional
    public void deletePost(Integer postId) {
        ForumPost post = getPost(postId);
        if (post == null) return;

        var currentUser = getCurrentUser();
        if (currentUser == null
                || post.getUser() == null
                || !post.getUser().getId().equals(currentUser.getId())) {
            return;
        }

        commentRepository.deleteByPostId(postId);
        likeRepository.deleteByPostId(postId);
        postRepository.deleteById(postId);
    }
@Transactional
    
    public Integer deleteComment(Integer commentId) {
        return commentRepository.findById(commentId)
                .map(comment -> {
                    var currentUser = getCurrentUser();
                    if (currentUser == null
                            || comment.getUser() == null
                            || !comment.getUser().getId().equals(currentUser.getId())) {
                        return null;
                    }

                    ForumPost post = comment.getPost();
                    commentRepository.delete(comment);
                    if (post != null) {
                        Integer current = post.getCommentsCount();
                        if (current == null || current <= 0) {
                            current = 0;
                        } else {
                            current -= 1;
                        }
                        post.setCommentsCount(current);
                        postRepository.save(post);
                        return post.getId();
                    }
                    return null;
                })
                .orElse(null);
    }

    public long getTotalPosts(){
        return postRepository.count();
    }

    public long getTotalUsers(){
        return userService.countUsers();
    }

    public List<User> getAllUsers() {
        return userService.findAllUsers();
    }

    public long getTotalComments(){
        return commentRepository.count();
    }

    public ForumComment getComment(Integer id) {
        return commentRepository.findById(id).orElse(null);
    }

    @Transactional
    public ForumComment saveComment(
            ForumComment comment
    ){

        comment.setCreatedAt(
                LocalDateTime.now()
        );

        comment.setVerifiedAnswer(false);

        ForumComment saved =
                commentRepository.save(comment);

        ForumPost post = comment.getPost();

        Integer current = post.getCommentsCount();
        if(current == null) current = 0;
        post.setCommentsCount(current + 1);

        postRepository.save(post);

        return saved;
    }

    // helper: get a current user from session
    public com.lokanusa.backend.user.User getCurrentUser(){
        return (com.lokanusa.backend.user.User) session.getAttribute("user");
    }
@Transactional
    
    public boolean toggleLike(Integer postId){
        var user = getCurrentUser();
        if(user == null) return false;

        boolean exists = likeRepository.existsByPostIdAndUserId(postId, user.getId());

        if(exists){
            likeRepository.deleteByPostIdAndUserId(postId, user.getId());
        } else {
            ForumLike like = ForumLike.builder()
                    .post(getPost(postId))
                    .user(user)
                    .build();
            likeRepository.save(like);
        }

        // update likes count on post
        ForumPost post = getPost(postId);
        long count = likeRepository.countByPostId(postId);
        post.setLikesCount((int)count);
        postRepository.save(post);

        return !exists;
    }

    // ===== FITUR BERDASARKAN ROLE =====

    // --- EXPERT FEATURES ---
    /**
     * Tandai jawaban sebagai "Verified Answer" (hanya EXPERT yang bisa)
     */
    @Transactional
    public boolean markCommentAsVerified(Integer commentId) {
        var currentUser = getCurrentUser();
        
        // Hanya EXPERT yang bisa mark as verified
        if (currentUser == null || 
            currentUser.getRole() == null ||
            !currentUser.getRole().name().equals("EXPERT")) {
            return false;
        }

        return commentRepository.findById(commentId)
                .map(comment -> {
                    comment.setVerifiedAnswer(true);
                    commentRepository.save(comment);
                    return true;
                })
                .orElse(false);
    }

    /**
     * Unmark jawaban dari "Verified Answer"
     */
    @Transactional
    public boolean unmarkCommentAsVerified(Integer commentId) {
        var currentUser = getCurrentUser();
        
        if (currentUser == null || 
            currentUser.getRole() == null ||
            !currentUser.getRole().name().equals("EXPERT")) {
            return false;
        }

        return commentRepository.findById(commentId)
                .map(comment -> {
                    comment.setVerifiedAnswer(false);
                    commentRepository.save(comment);
                    return true;
                })
                .orElse(false);
    }

    /**
     * Get semua posts dari EXPERT users
     */
    public List<ForumPost> getExpertPosts() {
        // Filter manually karena tidak ada query khusus
        return getAllPosts().stream()
                .filter(post -> post.getUser() != null &&
                        post.getUser().getRole() != null &&
                        post.getUser().getRole().name().equals("EXPERT"))
                .toList();
    }

    /**
     * Get posts dengan prioritas EXPERT di awal
     */
    public List<ForumPost> getPrioritizedPosts() {
        List<ForumPost> allPosts = getAllPosts();
        List<ForumPost> expertPosts = new java.util.ArrayList<>();
        List<ForumPost> otherPosts = new java.util.ArrayList<>();

        for (ForumPost post : allPosts) {
            if (post.getUser() != null && 
                post.getUser().getRole() != null &&
                post.getUser().getRole().name().equals("EXPERT")) {
                expertPosts.add(post);
            } else {
                otherPosts.add(post);
            }
        }

        expertPosts.addAll(otherPosts);
        return expertPosts;
    }

    // --- ADMIN FEATURES ---
    /**
     * Delete post karena melanggar (hanya ADMIN)
     */
    @Transactional
    public boolean deletePostAsAdmin(Integer postId) {
        var currentUser = getCurrentUser();
        
        // Hanya ADMIN yang bisa
        if (currentUser == null || 
            currentUser.getRole() == null ||
            !currentUser.getRole().name().equals("ADMIN")) {
            return false;
        }

        ForumPost post = getPost(postId);
        if (post == null) return false;

        // Delete semua comments dan likes
        commentRepository.deleteByPostId(postId);
        likeRepository.deleteByPostId(postId);
        postRepository.deleteById(postId);
        return true;
    }

    /**
     * Blokir user dari posting (hanya ADMIN)
     */
    @Transactional
    public boolean blockUser(Integer userId) {
        var currentUser = getCurrentUser();
        
        if (!isAdmin(currentUser)) {
            return false;
        }

        var user = userService.findById(userId);
        if (user == null || user.getRole() == UserRole.ADMIN ||
            currentUser.getId().equals(userId)) {
            return false;
        }

        return userService.blockUser(userId);
    }

    /**
     * Unblokir user (hanya ADMIN)
     */
    @Transactional
    public boolean unblockUser(Integer userId) {
        var currentUser = getCurrentUser();
        
        if (!isAdmin(currentUser)) {
            return false;
        }

        var user = userService.findById(userId);
        if (user == null || user.getRole() == UserRole.ADMIN) {
            return false;
        }

        return userService.unblockUser(userId);
    }

    /**
     * Save/Update kategori forum (hanya ADMIN)
     */
    @Transactional
    public ForumCategory saveCategory(ForumCategory category) {
        var currentUser = getCurrentUser();
        
        if (currentUser == null || 
            currentUser.getRole() == null ||
            !currentUser.getRole().name().equals("ADMIN")) {
            return null;
        }

        return categoryRepository.save(category);
    }

    /**
     * Delete kategori (hanya ADMIN)
     */
    @Transactional
    public boolean deleteCategory(Integer categoryId) {
        var currentUser = getCurrentUser();
        
        if (currentUser == null || 
            currentUser.getRole() == null ||
            !currentUser.getRole().name().equals("ADMIN")) {
            return false;
        }

        try {
            categoryRepository.deleteById(categoryId);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // --- CONTRIBUTOR FEATURES ---
    /**
     * Edit post sendiri (CONTRIBUTOR/EXPERT bisa)
     */
    public ForumPost editPostIfOwner(Integer postId, String newTitle, String newContent, Integer categoryId) {
        var currentUser = getCurrentUser();
        if (currentUser == null) return null;

        ForumPost post = getPost(postId);
        if (post == null) return null;

        // Hanya owner yang bisa edit
        if (!post.getUser().getId().equals(currentUser.getId())) {
            return null;
        }

        post.setTitle(newTitle);
        post.setContent(newContent);
        
        ForumCategory category = getCategory(categoryId);
        if (category != null) {
            post.setCategory(category);
        }

        return savePost(post);
    }

    /**
     * Check apakah user adalah EXPERT
     */
    public boolean isExpert(com.lokanusa.backend.user.User user) {
        return user != null && 
               user.getRole() != null && 
               user.getRole().name().equals("EXPERT");
    }

    /**
     * Check apakah user adalah ADMIN
     */
    public boolean isAdmin(com.lokanusa.backend.user.User user) {
        return user != null && 
               user.getRole() != null && 
               user.getRole().name().equals("ADMIN");
    }

}


