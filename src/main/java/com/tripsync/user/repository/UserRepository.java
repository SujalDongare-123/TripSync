package com.tripsync.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tripsync.user.entity.User;


public interface UserRepository extends JpaRepository<User, Long> 
{
	Optional<User>  findByEmail(String email);  //Can we create an object of a repository interface?We cannot directly instantiate an interface. Spring Data JPA creates a proxy object at runtime and registers it as a Spring bean.

}
