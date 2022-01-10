package com.church.attendancemanager.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"class_group_id", "classDate"})})
public class AttendanceRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)

    private Integer id;

    @Column(nullable = false)
    private Date fillDate;

    @Column(nullable = false)
    private Date classDate;

    @Column(nullable = false)
    private String applicant;

    @JoinColumn(nullable = false)
    @ManyToOne
    private ClassGroup classGroup;

    @Column(nullable = false)
    @OneToMany
    private List<Attendance> attendance;

    @Column(nullable = false)
    private Integer newStudentNum;

    @ManyToMany
    private List<Person> newStudent;

    private Integer subTeacherNum;

    @ManyToMany
    private List<Person> subTeacher;

}
