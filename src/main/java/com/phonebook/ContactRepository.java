package com.phonebook;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ContactRepository extends JpaRepository<Contact, Long> {
    List<Contact> findByUserUsername(String username);

    @Query("SELECT c FROM Contact c WHERE c.user.username = :username AND " +
            "(LOWER(c.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(c.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(c.middleName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(c.position) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Contact> searchByUser(@Param("username") String username, @Param("search") String search);

    List<Contact> findByUser(User user);

    @Query("SELECT c FROM Contact c WHERE c.user.username = :username AND " +
            "(LOWER(c.lastName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
            "LOWER(c.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
            "LOWER(c.middleName) LIKE LOWER(CONCAT('%', :name, '%')))")
    List<Contact> findByUserUsernameAndName(@Param("username") String username,
                                            @Param("name") String name);

    @Query("SELECT c FROM Contact c WHERE c.user.username = :username AND " +
            "LOWER(c.position) LIKE LOWER(CONCAT('%', :position, '%'))")
    List<Contact> findByUserUsernameAndPosition(@Param("username") String username,
                                                @Param("position") String position);

    @Query("SELECT c FROM Contact c WHERE c.user.username = :username AND " +
            "(LOWER(c.lastName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
            "LOWER(c.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
            "LOWER(c.middleName) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
            "LOWER(c.position) LIKE LOWER(CONCAT('%', :position, '%'))")
    List<Contact> findByUserUsernameAndNameAndPosition(@Param("username") String username,
                                                       @Param("name") String name,
                                                       @Param("position") String position);
}