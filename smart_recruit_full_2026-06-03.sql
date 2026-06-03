-- MySQL dump 10.13  Distrib 8.0.42, for Win64 (x86_64)
--
-- Host: localhost    Database: smart_recruit
-- ------------------------------------------------------
-- Server version	8.0.42

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `smart_recruit`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `smart_recruit` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `smart_recruit`;

--
-- Table structure for table `biz_application`
--

DROP TABLE IF EXISTS `biz_application`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `biz_application` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `resume_id` bigint NOT NULL COMMENT '关联的简历ID',
  `job_id` bigint NOT NULL COMMENT '投递的职位ID',
  `current_stage` tinyint NOT NULL DEFAULT '1' COMMENT '业务核心状态: 1-新投递, 2-初筛通过, 3-一面流转中, 4-二面流转中, 5-待发Offer, 6-已入职, -1-淘汰入库',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '投递时间',
  `user_id` bigint DEFAULT NULL COMMENT '候选人用户ID(兼容新代码)',
  `job_post_id` bigint DEFAULT NULL COMMENT '岗位ID(兼容新代码)',
  `status` varchar(32) DEFAULT NULL COMMENT '状态(兼容新代码)',
  `ai_copilot_data` json DEFAULT NULL COMMENT 'AI辅助面试数据(兼容新代码)',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间(兼容新代码)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_app_user_job` (`user_id`,`job_post_id`),
  KEY `fk_app_resume` (`resume_id`),
  KEY `fk_app_job` (`job_id`),
  KEY `idx_app_job_status` (`job_post_id`,`status`),
  CONSTRAINT `fk_app_job` FOREIGN KEY (`job_id`) REFERENCES `hr_job_post` (`id`),
  CONSTRAINT `fk_app_resume` FOREIGN KEY (`resume_id`) REFERENCES `cv_resume` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=101 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='投递流转主表(状态机表)';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `biz_application`
--

LOCK TABLES `biz_application` WRITE;
/*!40000 ALTER TABLE `biz_application` DISABLE KEYS */;
INSERT INTO `biz_application` VALUES (1,1,1,1,'2026-06-01 09:50:00',3,1,'APPLIED',NULL,'2026-06-01 09:50:00'),(2,1,2,3,'2026-06-01 09:51:00',3,2,'INTERVIEW',NULL,'2026-06-01 10:20:00'),(3,2,3,5,'2026-06-01 09:52:00',4,3,'OFFERED',NULL,'2026-06-01 10:30:00'),(4,2,4,-1,'2026-06-01 09:53:00',4,4,'REJECTED',NULL,'2026-06-01 10:35:00'),(5,3,1,-1,'2026-06-01 09:49:00',1,1,'REJECTED',NULL,'2026-06-01 09:49:00'),(100,3,2,5,'2026-06-03 08:29:01',1,2,'OFFERED',NULL,'2026-06-03 08:29:01');
/*!40000 ALTER TABLE `biz_application` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `biz_application_log`
--

DROP TABLE IF EXISTS `biz_application_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `biz_application_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `application_id` bigint NOT NULL COMMENT '申请ID',
  `from_status` varchar(32) DEFAULT NULL COMMENT '原状态',
  `to_status` varchar(32) NOT NULL COMMENT '目标状态',
  `operator_user_id` bigint NOT NULL COMMENT '操作人',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_app_log_app` (`application_id`,`id`),
  CONSTRAINT `fk_app_log_main` FOREIGN KEY (`application_id`) REFERENCES `biz_application` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=105 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='投递状态流转日志';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `biz_application_log`
--

LOCK TABLES `biz_application_log` WRITE;
/*!40000 ALTER TABLE `biz_application_log` DISABLE KEYS */;
INSERT INTO `biz_application_log` VALUES (1,1,NULL,'APPLIED',3,'Candidate quick apply','2026-06-01 09:50:00'),(2,2,NULL,'APPLIED',3,'Candidate quick apply','2026-06-01 09:51:00'),(3,2,'APPLIED','SCREENING',2,'HR screening pass','2026-06-01 10:00:00'),(4,2,'SCREENING','INTERVIEW',2,'Move to interview','2026-06-01 10:10:00'),(5,3,NULL,'APPLIED',4,'Candidate quick apply','2026-06-01 09:52:00'),(6,3,'APPLIED','SCREENING',2,'HR screening pass','2026-06-01 10:00:00'),(7,3,'SCREENING','INTERVIEW',2,'Move to interview','2026-06-01 10:10:00'),(8,3,'INTERVIEW','OFFERED',2,'Interview pass','2026-06-01 10:30:00'),(9,4,NULL,'APPLIED',4,'Candidate quick apply','2026-06-01 09:53:00'),(10,4,'APPLIED','REJECTED',2,'Not fit for current role','2026-06-01 10:35:00'),(11,5,NULL,'APPLIED',1,'Seed admin baseline apply','2026-06-01 09:49:00'),(12,5,'APPLIED','REJECTED',2,'Seed admin baseline rejected','2026-06-01 09:49:10'),(100,5,'REJECTED','REJECTED',1,'core smoke move','2026-06-03 08:29:01'),(101,100,NULL,'APPLIED',1,'Candidate quick apply','2026-06-03 08:29:01'),(102,100,'APPLIED','SCREENING',1,'offer flow smoke move','2026-06-03 08:29:01'),(103,100,'SCREENING','INTERVIEW',1,'offer flow smoke move','2026-06-03 08:29:01'),(104,100,'INTERVIEW','OFFERED',1,'offer flow smoke move','2026-06-03 08:29:01');
/*!40000 ALTER TABLE `biz_application_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `biz_hc_request`
--

DROP TABLE IF EXISTS `biz_hc_request`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `biz_hc_request` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `request_no` varchar(64) NOT NULL COMMENT 'request number',
  `dept_id` bigint DEFAULT NULL COMMENT 'department id',
  `requester_user_id` bigint NOT NULL COMMENT 'requester user id',
  `job_title` varchar(128) NOT NULL COMMENT 'requested job title',
  `level_name` varchar(64) DEFAULT NULL COMMENT 'expected level',
  `headcount` int NOT NULL DEFAULT '1' COMMENT 'required headcount',
  `budget_min` decimal(10,2) DEFAULT NULL COMMENT 'budget min salary',
  `budget_max` decimal(10,2) DEFAULT NULL COMMENT 'budget max salary',
  `urgency` varchar(16) NOT NULL DEFAULT 'MEDIUM' COMMENT 'LOW/MEDIUM/HIGH',
  `reason` text COMMENT 'business reason',
  `status` varchar(24) NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/PENDING_MANAGER/PENDING_HRBP/APPROVED/REJECTED/CANCELLED',
  `manager_approver_user_id` bigint NOT NULL COMMENT 'manager approver user id',
  `hrbp_approver_user_id` bigint NOT NULL COMMENT 'hrbp approver user id',
  `manager_approve_time` datetime DEFAULT NULL COMMENT 'manager approval time',
  `hrbp_approve_time` datetime DEFAULT NULL COMMENT 'hrbp approval time',
  `submitted_time` datetime DEFAULT NULL COMMENT 'submit time',
  `reject_reason` varchar(255) DEFAULT NULL COMMENT 'reject reason',
  `remark` varchar(255) DEFAULT NULL COMMENT 'remark',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_hc_request_no` (`request_no`),
  KEY `idx_hc_status_dept` (`status`,`dept_id`,`id`),
  KEY `idx_hc_requester_status` (`requester_user_id`,`status`,`id`),
  KEY `idx_hc_approver_status` (`manager_approver_user_id`,`hrbp_approver_user_id`,`status`),
  KEY `fk_hc_hrbp_approver` (`hrbp_approver_user_id`),
  CONSTRAINT `fk_hc_hrbp_approver` FOREIGN KEY (`hrbp_approver_user_id`) REFERENCES `sys_user` (`id`),
  CONSTRAINT `fk_hc_manager_approver` FOREIGN KEY (`manager_approver_user_id`) REFERENCES `sys_user` (`id`),
  CONSTRAINT `fk_hc_requester` FOREIGN KEY (`requester_user_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=101 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='HC request and multi-level approval flow';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `biz_hc_request`
--

LOCK TABLES `biz_hc_request` WRITE;
/*!40000 ALTER TABLE `biz_hc_request` DISABLE KEYS */;
INSERT INTO `biz_hc_request` VALUES (1,'HC202606010900000011',2,2,'Java Backend Engineer','P6',2,20000.00,32000.00,'HIGH','Backend demand is increasing and needs immediate hiring.','APPROVED',1,2,'2026-06-01 09:20:00','2026-06-01 09:25:00','2026-06-01 09:15:00','','Approved baseline HC request','2026-06-01 09:12:00','2026-06-01 09:25:00'),(2,'HC202606010900000022',3,2,'Product Data Analyst','P5',1,15000.00,24000.00,'MEDIUM','Need one data analyst for conversion funnel optimization.','PENDING_HRBP',1,2,'2026-06-01 09:40:00',NULL,'2026-06-01 09:35:00','','Pending HRBP approval','2026-06-01 09:32:00','2026-06-01 09:40:00'),(100,'HC202606030828593811',2,1,'Smoke HC Java Engineer','P6',1,18000.00,28000.00,'HIGH','smoke hc request','APPROVED',1,2,'2026-06-03 08:28:59','2026-06-03 08:28:59','2026-06-03 08:28:59','','smoke create','2026-06-03 08:28:59','2026-06-03 08:28:59');
/*!40000 ALTER TABLE `biz_hc_request` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `biz_interview_record`
--

DROP TABLE IF EXISTS `biz_interview_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `biz_interview_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `application_id` bigint NOT NULL COMMENT '关联具体的某次投递ID',
  `interviewer_id` bigint NOT NULL COMMENT '关联面试官用户ID',
  `ai_copilot_data` json DEFAULT NULL COMMENT '存放面试前 AI 生成的雷达图分数与针对性探针面试题',
  `manual_score` int DEFAULT NULL COMMENT '面试官人工打分(1-100)',
  `comments` text COMMENT '面试官综合面试评语',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '记录生成时间',
  PRIMARY KEY (`id`),
  KEY `fk_record_app` (`application_id`),
  KEY `fk_record_user` (`interviewer_id`),
  CONSTRAINT `fk_record_app` FOREIGN KEY (`application_id`) REFERENCES `biz_application` (`id`),
  CONSTRAINT `fk_record_user` FOREIGN KEY (`interviewer_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='面试面评记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `biz_interview_record`
--

LOCK TABLES `biz_interview_record` WRITE;
/*!40000 ALTER TABLE `biz_interview_record` DISABLE KEYS */;
INSERT INTO `biz_interview_record` VALUES (1,2,2,'{\"radar\": {\"skillMatch\": 80, \"stabilityRisk\": 40}, \"questions\": [{\"intent\": \"Validate practical depth\", \"question\": \"Describe one high-concurrency optimization case you delivered.\"}]}',85,'Candidate communication is clear and experience is credible.','2026-06-01 10:12:00');
/*!40000 ALTER TABLE `biz_interview_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `biz_interview_reminder_log`
--

DROP TABLE IF EXISTS `biz_interview_reminder_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `biz_interview_reminder_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `schedule_id` bigint NOT NULL COMMENT 'interview schedule id',
  `target` varchar(16) NOT NULL COMMENT 'CANDIDATE/INTERVIEWER',
  `reminder_type` varchar(24) NOT NULL COMMENT 'UPCOMING/PENDING_CONFIRM',
  `send_status` varchar(16) NOT NULL DEFAULT 'SENT' COMMENT 'SENT/FAILED',
  `payload_json` json DEFAULT NULL COMMENT 'reminder payload json',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_reminder_schedule_time` (`schedule_id`,`create_time`),
  KEY `idx_reminder_target_type` (`target`,`reminder_type`,`id`),
  CONSTRAINT `fk_reminder_schedule` FOREIGN KEY (`schedule_id`) REFERENCES `biz_interview_schedule` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='interview reminder logs';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `biz_interview_reminder_log`
--

LOCK TABLES `biz_interview_reminder_log` WRITE;
/*!40000 ALTER TABLE `biz_interview_reminder_log` DISABLE KEYS */;
INSERT INTO `biz_interview_reminder_log` VALUES (1,1,'CANDIDATE','UPCOMING','SENT','{\"status\": \"CONFIRMED\", \"meetingType\": \"ONLINE\", \"applicationId\": 2, \"scheduledTime\": \"2026-06-02 15:00:00\"}','2026-06-01 11:36:00'),(2,1,'INTERVIEWER','UPCOMING','SENT','{\"status\": \"CONFIRMED\", \"meetingType\": \"ONLINE\", \"applicationId\": 2, \"scheduledTime\": \"2026-06-02 15:00:00\"}','2026-06-01 11:36:05');
/*!40000 ALTER TABLE `biz_interview_reminder_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `biz_interview_schedule`
--

DROP TABLE IF EXISTS `biz_interview_schedule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `biz_interview_schedule` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `application_id` bigint NOT NULL COMMENT 'application id',
  `candidate_user_id` bigint NOT NULL COMMENT 'candidate user id',
  `interviewer_user_id` bigint NOT NULL COMMENT 'interviewer user id',
  `scheduler_user_id` bigint NOT NULL COMMENT 'HR/Admin scheduler user id',
  `scheduled_time` datetime NOT NULL COMMENT 'planned interview time',
  `duration_minutes` int NOT NULL DEFAULT '60' COMMENT 'duration in minutes',
  `meeting_type` varchar(24) NOT NULL DEFAULT 'ONLINE' COMMENT 'ONLINE/OFFLINE/PHONE',
  `meeting_link` varchar(512) DEFAULT NULL COMMENT 'meeting link for online interview',
  `meeting_address` varchar(255) DEFAULT NULL COMMENT 'meeting address for offline interview',
  `status` varchar(24) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/CONFIRMED/CANCELLED/COMPLETED',
  `candidate_confirm_status` varchar(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/CONFIRMED/DECLINED',
  `interviewer_confirm_status` varchar(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/CONFIRMED/DECLINED',
  `candidate_notify_status` varchar(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/SENT/FAILED',
  `interviewer_notify_status` varchar(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/SENT/FAILED',
  `candidate_notify_time` datetime DEFAULT NULL COMMENT 'candidate notify timestamp',
  `interviewer_notify_time` datetime DEFAULT NULL COMMENT 'interviewer notify timestamp',
  `candidate_confirm_time` datetime DEFAULT NULL COMMENT 'candidate confirm timestamp',
  `interviewer_confirm_time` datetime DEFAULT NULL COMMENT 'interviewer confirm timestamp',
  `cancel_reason` varchar(255) DEFAULT NULL COMMENT 'cancel reason',
  `remark` varchar(255) DEFAULT NULL COMMENT 'remark',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_sched_app_status_time` (`application_id`,`status`,`scheduled_time`),
  KEY `idx_sched_candidate_status_time` (`candidate_user_id`,`status`,`scheduled_time`),
  KEY `idx_sched_interviewer_status_time` (`interviewer_user_id`,`status`,`scheduled_time`),
  CONSTRAINT `fk_sched_application` FOREIGN KEY (`application_id`) REFERENCES `biz_application` (`id`),
  CONSTRAINT `fk_sched_candidate_user` FOREIGN KEY (`candidate_user_id`) REFERENCES `sys_user` (`id`),
  CONSTRAINT `fk_sched_interviewer_user` FOREIGN KEY (`interviewer_user_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=101 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='interview schedule and notification status';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `biz_interview_schedule`
--

LOCK TABLES `biz_interview_schedule` WRITE;
/*!40000 ALTER TABLE `biz_interview_schedule` DISABLE KEYS */;
INSERT INTO `biz_interview_schedule` VALUES (1,2,3,2,2,'2026-06-02 15:00:00',60,'ONLINE','https://meeting.local/interview/1001','','CONFIRMED','CONFIRMED','CONFIRMED','SENT','SENT','2026-06-01 11:35:00','2026-06-01 11:35:05','2026-06-01 11:40:00','2026-06-01 11:39:30','','Round-1 technical interview','2026-06-01 11:30:00','2026-06-01 11:40:00'),(2,3,4,2,2,'2026-06-03 10:30:00',45,'ONLINE','https://meeting.local/interview/1002','','CANCELLED','DECLINED','PENDING','SENT','PENDING','2026-06-01 11:36:00',NULL,'2026-06-01 11:50:00',NULL,'Candidate time conflict','Need reschedule','2026-06-01 11:32:00','2026-06-01 11:50:00'),(100,2,3,2,1,'2026-06-04 08:29:00',60,'ONLINE','https://meeting.local/smoke','','COMPLETED','CONFIRMED','CONFIRMED','SENT','SENT','2026-06-03 08:29:01','2026-06-03 08:29:01','2026-06-03 08:29:01','2026-06-03 08:29:01','','smoke schedule create','2026-06-03 08:29:00','2026-06-03 08:29:00');
/*!40000 ALTER TABLE `biz_interview_schedule` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `biz_offer`
--

DROP TABLE IF EXISTS `biz_offer`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `biz_offer` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `application_id` bigint NOT NULL COMMENT 'biz_application.id',
  `candidate_user_id` bigint NOT NULL COMMENT 'candidate sys_user.id',
  `job_post_id` bigint NOT NULL COMMENT 'job_post.id',
  `hr_user_id` bigint NOT NULL COMMENT 'creator (HR/Admin)',
  `status` varchar(32) NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/PENDING_APPROVAL/APPROVED/REJECTED/CANDIDATE_PENDING/CANDIDATE_ACCEPTED/CANDIDATE_DECLINED/CANCELLED',
  `offer_title` varchar(128) NOT NULL DEFAULT '' COMMENT 'offer title',
  `offer_content` text COMMENT 'offer content',
  `salary_monthly` decimal(10,2) DEFAULT NULL COMMENT 'monthly salary',
  `expected_onboard_date` date DEFAULT NULL COMMENT 'expected onboard date',
  `approve_user_id` bigint DEFAULT NULL COMMENT 'approver user id',
  `approve_time` datetime DEFAULT NULL COMMENT 'approval time',
  `issue_time` datetime DEFAULT NULL COMMENT 'issue time to candidate',
  `candidate_confirm_time` datetime DEFAULT NULL COMMENT 'candidate confirm time',
  `candidate_remark` varchar(255) DEFAULT NULL COMMENT 'candidate confirm remark',
  `remark` varchar(255) DEFAULT NULL COMMENT 'business remark',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_offer_application` (`application_id`),
  KEY `idx_offer_candidate_status` (`candidate_user_id`,`status`,`id`),
  KEY `idx_offer_status_ctime` (`status`,`create_time`,`id`),
  KEY `idx_offer_job_status` (`job_post_id`,`status`,`id`)
) ENGINE=InnoDB AUTO_INCREMENT=101 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='offer flow table';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `biz_offer`
--

LOCK TABLES `biz_offer` WRITE;
/*!40000 ALTER TABLE `biz_offer` DISABLE KEYS */;
INSERT INTO `biz_offer` VALUES (1,3,4,3,2,'CANDIDATE_ACCEPTED','Recruitment Product Tech Manager Offer','Welcome to join us and drive recruitment platform upgrades.',32000.00,'2026-07-15',1,'2026-06-01 11:00:00','2026-06-01 11:10:00','2026-06-01 11:50:00','Accept and proceed onboarding','Candidate accepted, onboarding unlocked','2026-06-01 10:55:00','2026-06-01 11:50:00'),(100,100,1,2,1,'CANDIDATE_ACCEPTED','Offer-1780446541','Backend offer package',35000.00,'2026-07-01',1,'2026-06-03 08:29:02','2026-06-03 08:29:02','2026-06-03 08:29:02','accept by smoke','offer smoke','2026-06-03 08:29:01','2026-06-03 08:29:01');
/*!40000 ALTER TABLE `biz_offer` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `biz_onboarding_profile`
--

DROP TABLE IF EXISTS `biz_onboarding_profile`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `biz_onboarding_profile` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `offer_id` bigint NOT NULL COMMENT 'offer id',
  `candidate_user_id` bigint NOT NULL COMMENT 'candidate user id',
  `status` varchar(24) NOT NULL DEFAULT 'PENDING_SUBMISSION' COMMENT 'PENDING_SUBMISSION/SUBMITTED/VERIFIED/REJECTED',
  `real_name` varchar(64) DEFAULT NULL COMMENT 'real name',
  `phone` varchar(32) DEFAULT NULL COMMENT 'phone',
  `email` varchar(128) DEFAULT NULL COMMENT 'email',
  `id_card_no` varchar(64) DEFAULT NULL COMMENT 'id card number',
  `bank_account_name` varchar(64) DEFAULT NULL COMMENT 'bank account name',
  `bank_account_no` varchar(64) DEFAULT NULL COMMENT 'bank account number',
  `bank_name` varchar(128) DEFAULT NULL COMMENT 'bank name',
  `emergency_contact_name` varchar(64) DEFAULT NULL COMMENT 'emergency contact name',
  `emergency_contact_phone` varchar(32) DEFAULT NULL COMMENT 'emergency contact phone',
  `education_proof_url` varchar(255) DEFAULT NULL COMMENT 'education proof image/file url',
  `identity_card_front_url` varchar(255) DEFAULT NULL COMMENT 'id card front image url',
  `identity_card_back_url` varchar(255) DEFAULT NULL COMMENT 'id card back image url',
  `address` varchar(255) DEFAULT NULL COMMENT 'address',
  `submit_time` datetime DEFAULT NULL COMMENT 'candidate submit time',
  `verify_user_id` bigint DEFAULT NULL COMMENT 'verifier user id',
  `verify_time` datetime DEFAULT NULL COMMENT 'verify/reject time',
  `reject_reason` varchar(255) DEFAULT NULL COMMENT 'reject reason',
  `remark` varchar(255) DEFAULT NULL COMMENT 'remark',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_onboard_offer` (`offer_id`),
  KEY `idx_onboard_candidate_status` (`candidate_user_id`,`status`,`id`),
  KEY `idx_onboard_status_verify` (`status`,`verify_user_id`,`id`),
  CONSTRAINT `fk_onboard_candidate` FOREIGN KEY (`candidate_user_id`) REFERENCES `sys_user` (`id`),
  CONSTRAINT `fk_onboard_offer` FOREIGN KEY (`offer_id`) REFERENCES `biz_offer` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=101 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='candidate onboarding profile';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `biz_onboarding_profile`
--

LOCK TABLES `biz_onboarding_profile` WRITE;
/*!40000 ALTER TABLE `biz_onboarding_profile` DISABLE KEYS */;
INSERT INTO `biz_onboarding_profile` VALUES (1,1,4,'VERIFIED','Li Si','13800000004','li@candidate.local','310101199901011234','Li Si','6222028888880001','ICBC Shanghai','Li Parent','13800009999','files/edu/li-master.png','files/id/li-front.png','files/id/li-back.png','Shanghai Pudong','2026-06-03 08:29:00',1,'2026-06-03 08:29:00','','smoke submit onboarding','2026-06-01 11:51:00','2026-06-01 11:51:00'),(100,100,1,'PENDING_SUBMISSION','','','','','','','','','','','','','',NULL,NULL,NULL,'','','2026-06-03 08:29:01','2026-06-03 08:29:01');
/*!40000 ALTER TABLE `biz_onboarding_profile` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `biz_talent_pool`
--

DROP TABLE IF EXISTS `biz_talent_pool`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `biz_talent_pool` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `candidate_user_id` bigint NOT NULL COMMENT 'candidate user id',
  `resume_id` bigint DEFAULT NULL COMMENT 'latest resume id',
  `owner_user_id` bigint DEFAULT NULL COMMENT 'owner HR user id',
  `source` varchar(32) NOT NULL DEFAULT 'MANUAL' COMMENT 'MANUAL/APPLICATION/OFFER/IMPORT',
  `pool_status` varchar(24) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE/COMMUNICATING/RESERVE/BLACKLISTED',
  `tags` varchar(255) DEFAULT NULL COMMENT 'comma separated tags',
  `last_contact_time` datetime DEFAULT NULL COMMENT 'last contact time',
  `blacklist_flag` tinyint NOT NULL DEFAULT '0' COMMENT '0-normal,1-blacklist',
  `blacklist_reason` varchar(255) DEFAULT NULL COMMENT 'reason when blacklisted',
  `remark` varchar(255) DEFAULT NULL COMMENT 'remark',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_talent_candidate` (`candidate_user_id`),
  KEY `idx_pool_status_owner` (`pool_status`,`owner_user_id`,`id`),
  KEY `idx_pool_blacklist` (`blacklist_flag`,`pool_status`,`id`),
  KEY `idx_pool_resume` (`resume_id`),
  CONSTRAINT `fk_pool_candidate_user` FOREIGN KEY (`candidate_user_id`) REFERENCES `sys_user` (`id`),
  CONSTRAINT `fk_pool_resume` FOREIGN KEY (`resume_id`) REFERENCES `cv_resume` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='talent pool and blacklist';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `biz_talent_pool`
--

LOCK TABLES `biz_talent_pool` WRITE;
/*!40000 ALTER TABLE `biz_talent_pool` DISABLE KEYS */;
INSERT INTO `biz_talent_pool` VALUES (1,3,1,2,'MANUAL','RESERVE','smoke,backend','2026-06-03 08:29:02',0,'','talent smoke init','2026-06-01 11:20:00','2026-06-01 11:20:00'),(2,4,2,2,'OFFER','BLACKLISTED','ai,product-tech','2026-06-01 11:25:00',1,'Candidate no-show twice in history','Temporarily paused','2026-06-01 11:25:00','2026-06-01 11:25:00');
/*!40000 ALTER TABLE `biz_talent_pool` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cv_resume`
--

DROP TABLE IF EXISTS `cv_resume`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cv_resume` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '关联C端求职者用户ID',
  `original_file_url` varchar(255) DEFAULT NULL COMMENT '原 PDF/Word 文件存储地址',
  `ai_parsed_json` json DEFAULT NULL COMMENT '大模型解析后的结构化文本JSON',
  `core_skills` varchar(500) DEFAULT NULL COMMENT '大模型提取的核心技能标签(用于HR模糊检索)',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_resume_user` (`user_id`),
  KEY `idx_resume_update_id` (`update_time`,`id`),
  CONSTRAINT `fk_resume_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='简历主表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cv_resume`
--

LOCK TABLES `cv_resume` WRITE;
/*!40000 ALTER TABLE `cv_resume` DISABLE KEYS */;
INSERT INTO `cv_resume` VALUES (1,3,'resume/candidate_zhang_java.pdf','{\"name\": \"Zhang San\", \"phone\": \"13800000003\", \"education\": \"Bachelor\", \"coreSkills\": [\"Java\", \"Spring Boot\", \"MySQL\", \"Redis\", \"JWT\"], \"recentCompany\": \"Nebula Tech\"}','Java,Spring Boot,MySQL,Redis,JWT','2026-06-01 09:30:00'),(2,4,'resume/candidate_li_ai.pdf','{\"name\": \"Li Si\", \"phone\": \"13800000004\", \"education\": \"Master\", \"coreSkills\": [\"Java\", \"Prompt Engineering\", \"NLP\", \"MySQL\", \"Redis\"], \"recentCompany\": \"Future AI\"}','Java,Prompt Engineering,NLP,MySQL,Redis','2026-06-01 09:31:00'),(3,1,'resume/admin_seed_baseline.pdf','{\"name\": \"Admin Test\", \"phone\": \"13800000001\", \"education\": \"Bachelor\", \"coreSkills\": [\"Java\", \"Spring Boot\", \"MySQL\"], \"recentCompany\": \"Internal\"}','Java,Spring Boot,MySQL','2026-06-01 09:32:00');
/*!40000 ALTER TABLE `cv_resume` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hr_department`
--

DROP TABLE IF EXISTS `hr_department`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hr_department` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `parent_id` int NOT NULL DEFAULT '0' COMMENT '父级部门ID(0表示顶级部门)',
  `dept_name` varchar(50) NOT NULL COMMENT '部门名称',
  `leader_id` bigint DEFAULT NULL COMMENT '部门业务主管ID(关联sys_user)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `name` varchar(128) DEFAULT NULL COMMENT '部门名称(兼容新代码)',
  `manager_user_id` bigint DEFAULT NULL COMMENT '负责人用户ID(兼容新代码)',
  `sort_no` int NOT NULL DEFAULT '0' COMMENT '排序号(兼容新代码)',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间(兼容新代码)',
  PRIMARY KEY (`id`),
  KEY `idx_dept_parent_sort` (`parent_id`,`sort_no`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='部门架构表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hr_department`
--

LOCK TABLES `hr_department` WRITE;
/*!40000 ALTER TABLE `hr_department` DISABLE KEYS */;
INSERT INTO `hr_department` VALUES (1,0,'HQ',1,'2026-06-01 09:10:00','HQ',1,0,'2026-06-01 09:10:00'),(2,1,'Engineering',2,'2026-06-01 09:10:00','Engineering',2,10,'2026-06-01 09:10:00'),(3,1,'Product',2,'2026-06-01 09:10:00','Product',2,20,'2026-06-01 09:10:00'),(4,1,'HR',2,'2026-06-01 09:10:00','HR',2,30,'2026-06-01 09:10:00');
/*!40000 ALTER TABLE `hr_department` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hr_job_post`
--

DROP TABLE IF EXISTS `hr_job_post`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hr_job_post` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `dept_id` int NOT NULL COMMENT '归属部门ID',
  `job_title` varchar(100) NOT NULL COMMENT '职位名称',
  `salary_range` varchar(50) NOT NULL COMMENT '薪资范围(如: 15k-25k)',
  `city` varchar(50) NOT NULL COMMENT '工作城市',
  `jd_text` text NOT NULL COMMENT '职位描述文本(JD)',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '职位状态: 0-下架, 1-招聘中',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  PRIMARY KEY (`id`),
  KEY `fk_job_dept` (`dept_id`),
  CONSTRAINT `fk_job_dept` FOREIGN KEY (`dept_id`) REFERENCES `hr_department` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='职位发布表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hr_job_post`
--

LOCK TABLES `hr_job_post` WRITE;
/*!40000 ALTER TABLE `hr_job_post` DISABLE KEYS */;
INSERT INTO `hr_job_post` VALUES (1,2,'Java Backend Engineer','18k-30k','Shanghai','Build and optimize backend services for recruitment platform.',1,'2026-06-01 09:20:00'),(2,2,'AI Application Engineer','20k-35k','Shanghai','Integrate resume parsing and matching AI pipelines.',1,'2026-06-01 09:20:00'),(3,3,'Recruitment Product Tech Manager','25k-40k','Shanghai','Drive platform capability and process automation.',1,'2026-06-01 09:20:00'),(4,2,'Platform Reliability Engineer','22k-36k','Shanghai','Own reliability, observability and incident response.',1,'2026-06-01 09:20:00');
/*!40000 ALTER TABLE `hr_job_post` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `interview_evaluation`
--

DROP TABLE IF EXISTS `interview_evaluation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `interview_evaluation` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `application_id` bigint NOT NULL COMMENT '投递申请ID',
  `interviewer_user_id` bigint NOT NULL COMMENT '面试官用户ID',
  `technical_score` int NOT NULL COMMENT '技术能力分 0-100',
  `communication_score` int NOT NULL COMMENT '沟通表达分 0-100',
  `potential_score` int NOT NULL COMMENT '成长潜力分 0-100',
  `risk_notes` varchar(500) DEFAULT NULL COMMENT '风险点',
  `overall_comment` varchar(1000) DEFAULT NULL COMMENT '总评',
  `ai_suggestion_json` json DEFAULT NULL COMMENT 'AI根据面试打分生成的建议',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_eval_application` (`application_id`),
  KEY `idx_eval_interviewer` (`interviewer_user_id`),
  CONSTRAINT `fk_eval_application` FOREIGN KEY (`application_id`) REFERENCES `biz_application` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='面试官评价表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `interview_evaluation`
--

LOCK TABLES `interview_evaluation` WRITE;
/*!40000 ALTER TABLE `interview_evaluation` DISABLE KEYS */;
INSERT INTO `interview_evaluation` VALUES (1,2,2,86,80,83,'Need deeper architecture case follow-up.','Strong fundamentals; recommend an extra architecture round.','{\"risks\": [\"Limited architecture case depth\"], \"nextStep\": \"Arrange architecture deep-dive interview\", \"strengths\": [\"Solid backend foundation\"], \"hiringSuggestion\": \"HOLD\"}','2026-06-01 10:15:00','2026-06-01 10:15:00'),(2,3,2,90,88,89,'Risk is manageable.','Overall performance is strong; proceed to offer.','{\"risks\": [\"No major risk identified\"], \"nextStep\": \"Enter offer process\", \"strengths\": [\"Balanced AI and backend skills\"], \"hiringSuggestion\": \"GO\"}','2026-06-01 10:25:00','2026-06-01 10:25:00');
/*!40000 ALTER TABLE `interview_evaluation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `job_match_record`
--

DROP TABLE IF EXISTS `job_match_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `job_match_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '发起匹配的用户ID',
  `resume_id` bigint NOT NULL COMMENT '简历ID',
  `job_post_id` bigint NOT NULL COMMENT '岗位ID',
  `score` int NOT NULL COMMENT '匹配分',
  `evaluation` varchar(255) NOT NULL COMMENT '匹配点评',
  `ai_raw_json` json DEFAULT NULL COMMENT 'AI原始返回',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_match_user_resume` (`user_id`,`resume_id`),
  KEY `idx_match_job_score` (`job_post_id`,`score`),
  KEY `fk_match_resume` (`resume_id`),
  CONSTRAINT `fk_match_job` FOREIGN KEY (`job_post_id`) REFERENCES `job_post` (`id`),
  CONSTRAINT `fk_match_resume` FOREIGN KEY (`resume_id`) REFERENCES `cv_resume` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='简历岗位匹配记录';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `job_match_record`
--

LOCK TABLES `job_match_record` WRITE;
/*!40000 ALTER TABLE `job_match_record` DISABLE KEYS */;
INSERT INTO `job_match_record` VALUES (1,3,1,1,88,'Backend stack fit is high and stability awareness is good.','{\"score\": 88, \"evaluation\": \"Backend stack fit is high and stability awareness is good.\"}','2026-06-01 09:40:00'),(2,4,2,2,91,'AI engineering ability fits this role very well.','{\"score\": 91, \"evaluation\": \"AI engineering ability fits this role very well.\"}','2026-06-01 09:41:00');
/*!40000 ALTER TABLE `job_match_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `job_post`
--

DROP TABLE IF EXISTS `job_post`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `job_post` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(128) NOT NULL COMMENT '职位名',
  `description` text COMMENT '职位描述',
  `required_skills` varchar(1000) DEFAULT NULL COMMENT '所需技能,逗号分隔',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `status` varchar(16) NOT NULL DEFAULT 'OPEN' COMMENT 'OPEN/PAUSED/OFFLINE',
  `urgent_flag` tinyint NOT NULL DEFAULT '0' COMMENT '0-normal,1-urgent',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'update time',
  PRIMARY KEY (`id`),
  KEY `idx_job_status_urgent_create` (`status`,`urgent_flag`,`create_time`,`id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='岗位表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `job_post`
--

LOCK TABLES `job_post` WRITE;
/*!40000 ALTER TABLE `job_post` DISABLE KEYS */;
INSERT INTO `job_post` VALUES (1,'Java Backend Engineer','Build and optimize backend services for recruitment platform.','Java,Spring Boot,MyBatis-Plus,MySQL,Redis,JWT','2026-06-01 09:21:00','OPEN',1,'2026-06-01 09:21:00'),(2,'AI Application Engineer','Integrate resume parsing and matching AI pipelines.','Java,Spring Boot,Prompt Engineering,JSON,HTTP API','2026-06-01 09:21:00','OPEN',0,'2026-06-01 09:21:00'),(3,'Recruitment Product Tech Manager','Drive platform capability and process automation.','Architecture,Domain Modeling,Collaboration,Delivery','2026-06-01 09:21:00','OPEN',0,'2026-06-01 09:21:00'),(4,'Platform Reliability Engineer','Own reliability, observability and incident response.','Java,MySQL,Redis,Monitoring,SRE','2026-06-01 09:21:00','PAUSED',0,'2026-06-01 09:21:00');
/*!40000 ALTER TABLE `job_post` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_dict`
--

DROP TABLE IF EXISTS `sys_dict`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_dict` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `dict_type` varchar(64) NOT NULL COMMENT 'dictionary type',
  `dict_code` varchar(64) NOT NULL COMMENT 'dictionary code',
  `dict_label` varchar(128) NOT NULL COMMENT 'display label',
  `sort_no` int NOT NULL DEFAULT '0' COMMENT 'sort number',
  `enabled` tinyint NOT NULL DEFAULT '1' COMMENT '1-enabled,0-disabled',
  `remark` varchar(255) DEFAULT NULL COMMENT 'remark',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dict_type_code` (`dict_type`,`dict_code`),
  KEY `idx_dict_type_enabled_sort` (`dict_type`,`enabled`,`sort_no`,`id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='数据字典表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_dict`
--

LOCK TABLES `sys_dict` WRITE;
/*!40000 ALTER TABLE `sys_dict` DISABLE KEYS */;
INSERT INTO `sys_dict` VALUES (1,'education_level','junior_college','Junior College',10,1,'education level','2026-06-01 09:00:00','2026-06-01 09:00:00'),(2,'education_level','bachelor','Bachelor',20,1,'education level','2026-06-01 09:00:00','2026-06-01 09:00:00'),(3,'education_level','master','Master',30,1,'education level','2026-06-01 09:00:00','2026-06-01 09:00:00'),(4,'education_level','phd','PhD',40,1,'education level','2026-06-01 09:00:00','2026-06-01 09:00:00'),(5,'job_status','OPEN','Open',10,1,'job lifecycle status','2026-06-01 09:00:00','2026-06-01 09:00:00'),(6,'job_status','PAUSED','Paused',20,1,'job lifecycle status','2026-06-01 09:00:00','2026-06-01 09:00:00'),(7,'job_status','OFFLINE','Offline',30,1,'job lifecycle status','2026-06-01 09:00:00','2026-06-01 09:00:00'),(8,'offer_status','DRAFT','Draft',10,1,'offer lifecycle status','2026-06-01 09:00:00','2026-06-01 09:00:00'),(9,'offer_status','PENDING_APPROVAL','Pending Approval',20,1,'offer lifecycle status','2026-06-01 09:00:00','2026-06-01 09:00:00'),(10,'offer_status','APPROVED','Approved',30,1,'offer lifecycle status','2026-06-01 09:00:00','2026-06-01 09:00:00'),(11,'offer_status','REJECTED','Rejected',40,1,'offer lifecycle status','2026-06-01 09:00:00','2026-06-01 09:00:00'),(12,'offer_status','CANDIDATE_PENDING','Candidate Pending',50,1,'offer lifecycle status','2026-06-01 09:00:00','2026-06-01 09:00:00'),(13,'offer_status','CANDIDATE_ACCEPTED','Candidate Accepted',60,1,'offer lifecycle status','2026-06-01 09:00:00','2026-06-01 09:00:00'),(14,'offer_status','CANDIDATE_DECLINED','Candidate Declined',70,1,'offer lifecycle status','2026-06-01 09:00:00','2026-06-01 09:00:00'),(15,'offer_status','CANCELLED','Cancelled',80,1,'offer lifecycle status','2026-06-01 09:00:00','2026-06-01 09:00:00'),(16,'talent_pool_status','ACTIVE','Active',10,1,'talent pool status','2026-06-01 09:00:00','2026-06-01 09:00:00'),(17,'talent_pool_status','COMMUNICATING','Communicating',20,1,'talent pool status','2026-06-01 09:00:00','2026-06-01 09:00:00'),(18,'talent_pool_status','RESERVE','Reserve',30,1,'talent pool status','2026-06-01 09:00:00','2026-06-01 09:00:00'),(19,'talent_pool_status','BLACKLISTED','Blacklisted',40,1,'talent pool status','2026-06-01 09:00:00','2026-06-01 09:00:00');
/*!40000 ALTER TABLE `sys_dict` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user`
--

DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '登录名/用户名',
  `password_hash` varchar(255) NOT NULL COMMENT '密码密文',
  `role_type` tinyint NOT NULL COMMENT '角色枚举: 1-系统管理员, 2-HRBP, 3-部门主管, 4-面试官, 5-C端求职者',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user`
--

LOCK TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT INTO `sys_user` VALUES (1,'admin','123456',1,'13800000001','admin@smartrecruit.local','2026-06-01 09:00:00'),(2,'hr_lead','123456',2,'13800000002','hr@smartrecruit.local','2026-06-01 09:01:00'),(3,'candidate_zhang','123456',3,'13800000003','zhang@candidate.local','2026-06-01 09:02:00'),(4,'candidate_li','123456',3,'13800000004','li@candidate.local','2026-06-01 09:03:00'),(5,'interviewer_wang','123456',2,'13800000005','interviewer@smartrecruit.local','2026-06-01 09:04:00');
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping events for database 'smart_recruit'
--

--
-- Dumping routines for database 'smart_recruit'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-06-03  8:45:12
