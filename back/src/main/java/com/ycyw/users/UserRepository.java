package com.ycyw.users;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface UserRepository extends JpaRepository<User, UUID> {
  Optional<User> findByEmail(String email);

  List<User> findByRole(Role role);

  boolean existsByRoleAndEmailIn(Role role, Collection<String> emails);
}