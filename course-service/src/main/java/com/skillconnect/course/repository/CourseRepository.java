package com.skillconnect.course.repository;

import com.skillconnect.course.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findAllByOrderByIdDesc();

    @Query("select c from Course c where lower(c.title) like lower(concat('%', :q, '%')) "
            + "or lower(c.category) like lower(concat('%', :q, '%')) order by c.id desc")
    List<Course> search(@Param("q") String q);
}
