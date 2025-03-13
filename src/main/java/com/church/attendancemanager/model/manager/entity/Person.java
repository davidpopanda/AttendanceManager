package com.church.attendancemanager.model.manager.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import com.church.attendancemanager.model.manager.Sex;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
@Entity
@Table(uniqueConstraints = { @UniqueConstraint(columnNames = { "cnName" }) })
public class Person {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private String enName;

	@Column(nullable = false)
	private String cnName;

	private Integer phoneNum;

	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private Sex sex;

}
