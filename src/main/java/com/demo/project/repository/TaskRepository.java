package com.demo.project.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.project.entity.Tasks;
import com.demo.project.payload.TaskDto;
@Repository
public interface TaskRepository extends JpaRepository<Tasks, Long>{

	List<Tasks> findAllByUsersId(long userid);


}
