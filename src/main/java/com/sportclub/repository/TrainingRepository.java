package com.sportclub.repository;

import com.sportclub.model.Training;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrainingRepository extends JpaRepository<Training, Long> {

    List<Training> findAllByOrderByDateAscStartTimeAsc();
}
