package com.demo.project.serviceImpl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.demo.project.entity.Tasks;
import com.demo.project.entity.Users;
import com.demo.project.exception.APIException;
import com.demo.project.exception.TaskNotFound;
import com.demo.project.exception.UserNotFound;
import com.demo.project.payload.TaskDto;
import com.demo.project.repository.TaskRepository;
import com.demo.project.repository.UserRepository;
import com.demo.project.service.TaskService;

@Service

public class TaskServiceImpl implements TaskService{
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private TaskRepository taskRepository;
	
	@Autowired
	private ModelMapper modelMapper;
     
	// Save the tasks
	@Override
	public TaskDto saveTask(long userid, TaskDto taskDto) {
		Users user = userRepository.findById(userid).orElseThrow(
				() -> new UserNotFound(String.format("User Id %d is not found", userid)));
		Tasks task = modelMapper.map(taskDto, Tasks.class);
		task.setUsers(user);
		// After setting the user, we are storing the data in DB
		Tasks savedTask = taskRepository.save(task);
		return modelMapper.map(savedTask, TaskDto.class);
	}


    //Get All Tasks
	@Override
	public List<TaskDto> getAllTasks(long userid) {
		userRepository.findById(userid).orElseThrow(
				() -> new UserNotFound(String.format("User Id %d is not found", userid)));
		List<Tasks> tasks = taskRepository.findAllByUsersId(userid);
		return  tasks.stream().map(
				task -> modelMapper.map(task, TaskDto.class))
				.collect(Collectors.toList());
	}

     //Get Individual tasks
	@Override
	public TaskDto getTask(long userid, long taskid) {
		Users user = userRepository.findById(userid).orElseThrow(()
				-> new UserNotFound(String.format("User Id %d is not found", userid)));
		Tasks task = taskRepository.findById(taskid).orElseThrow(()
				-> new TaskNotFound(String.format("Task Id %d is not found", taskid)));
		if(user.getId()!=task.getUsers().getId()) {
			throw new APIException(String.format("Task Id %d is not belongs to User Id %d", taskid, userid));
		}
		return modelMapper.map(task, TaskDto.class);
	}

    //Delete the task
	@Override
	public void deleteTask(long userid, long taskid) {
		Users user = userRepository.findById(userid).orElseThrow(()
				-> new UserNotFound(String.format("User Id %d is not found", userid)));
		Tasks task = taskRepository.findById(taskid).orElseThrow(()
				-> new TaskNotFound(String.format("Task Id %d is not found", taskid)));
		if(user.getId()!=task.getUsers().getId()) {
			throw new APIException(String.format("Task Id %d is not belongs to User Id %d", taskid, userid));
	    }
	taskRepository.deleteById(taskid);
	
}
}
