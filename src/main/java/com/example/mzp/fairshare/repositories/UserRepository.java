package com.example.mzp.fairshare.repositories;

import com.example.mzp.fairshare.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {}