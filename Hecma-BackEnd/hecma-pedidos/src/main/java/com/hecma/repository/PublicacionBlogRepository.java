package com.hecma.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hecma.model.PublicacionBlog;

public interface PublicacionBlogRepository extends JpaRepository<PublicacionBlog, String> {
}
