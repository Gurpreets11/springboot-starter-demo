package com.gurpreet.demo.user.entity;

import com.gurpreet.authstarter.entity.BaseUser;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User extends BaseUser {
}
