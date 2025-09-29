package com.unboggling.controller;

import com.unboggling.dto.RoomRequest;
import com.unboggling.model.Room;
import com.unboggling.repositories.RoomRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

  private final RoomRepository roomRepository;

  @Autowired
  public RoomController(RoomRepository roomRepository) {
    this.roomRepository = roomRepository;
  }

  @GetMapping
  public List<Room> getAll() {
    return roomRepository.findAll();
  }

  @GetMapping("/{id}")
  public Room getById(@PathVariable Long id) {
    return roomRepository.findById(id).orElse(null);
  }

  @PostMapping
  public Room create(@RequestBody RoomRequest request) {
    Room room = new Room();
    room.setId(null);
    room.setName(request.getName());
    return roomRepository.save(room);
  }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    roomRepository.deleteById(id);
  }
}
