# 🐶 PetCare Box (펫케어 박스)

> **반려동물 맞춤형 온디바이스 AI 케어 & O2O 커머스 플랫폼**
> *Seamless Connection for Your Pet's Life*

![Project Banner](https://img.shields.io/badge/SSAFY-14th-blue?style=for-the-badge) ![Android](https://img.shields.io/badge/Android-Kotlin-3DDC84?style=for-the-badge&logo=android) ![SpringBoot](https://img.shields.io/badge/Spring%20Boot-3.x-6DB33F?style=for-the-badge&logo=springboot) ![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql)

## 📖 프로젝트 개요 (Overview)

**PetCare Box**는 1,500만 반려동물 양육 시대를 맞아, 파편화된 서비스(쇼핑, 병원 예약, 건강 상담)를 하나로 통합한 **올인원(All-in-One) 케어 플랫폼**입니다.

단순한 커머스를 넘어, **온디바이스 AI(MediaPipe)**를 통한 실시간 상담과 **Google Maps/NFC**를 활용한 O2O(Online to Offline) 경험을 제공하여, 반려동물의 생애주기 전반을 아우르는 끊김 없는 사용자 경험을 목표로 합니다.

---

## 👥 팀원 소개 (Team)

| 이름 | 역할 | 담당 업무 |
|:---:|:---:|:---|
| **오우택** | **팀장 / Android & Backend** | 기획 총괄, UI/UX 설계, 상품/주문 프로세스 구현, NFC 기능 개발|
| **이태희** | **팀원 / Android & Backend** | DB 설계, 병원 예약 시스템(Google Maps), 하이브리드 AI(MediaPipe/OpenAI) 연동|

---

## 🛠️ 기술 스택 (Tech Stack)

### Client (Android)
* **Language:** Kotlin
* **Network:** Retrofit2
* **UI/UX:** XML Layout, Custom Dialogs
* **Map & Location:** Google Maps SDK
* **AI:** MediaPipe (On-Device LLM)
* **Hardware:** NFC Sensor

### Server (Back-End)
* **Framework:** Spring Boot 3.x
* **Language:** Java 17
* **Database:** MySQL
* **ORM:** MyBatis (Mapper XML)
* **AI API:** OpenAI API (GPT-4o-mini)
* **Notification:** FCM (Firebase Cloud Messaging)

---

## 🌟 핵심 기능 (Key Features)

### 1. 🤖 하이브리드 AI 상담 시스템 (Hybrid AI System)
* **On-Device AI (MediaPipe):** 인터넷 연결 없이도 동작하는 내장형 AI 챗봇이 반려동물 관련 기본 질문에 즉각 응답합니다. (RAG 기반 데이터 활용)
* **Server-Side AI (OpenAI GPT-4o-mini):** 서버와 연동하여 반려동물의 나이, 품종, 건강 상태를 분석하고 **'1주일 치 맞춤형 건강 관리 플랜'**을 생성해줍니다.

### 2. 🏥 지도 기반 병원 예약 (Map-based Reservation)
* Google Maps API를 통해 주변 동물병원 위치를 마커로 시각화합니다.
* 원하는 병원을 선택하여 즉시 진료 예약을 할 수 있으며, 예약 확정 시 **FCM 알림**("{날짜} {시간}에 {병원명} 예약이 확정되었습니다.")이 발송됩니다.

### 3. 🛍️ 스마트 오더 & NFC 픽업 (Smart Order & NFC)
* 카테고리별 상품 조회 및 장바구니 기능을 제공합니다.
* **NFC 체크인:** 앱으로 주문/예약 후 오프라인 매장에 방문하여 NFC 태그를 태깅하면, 서버와 통신하여 즉시 수령 확인 및 체크인이 완료됩니다.
* 과거 주문 내역을 통한 원터치 재주문 기능을 지원합니다.

### 4. 💌 개인화 및 알림 (Personalization & Notification)
* **맞춤형 UX:** 로그인 시 "몽이 보호자님"과 같이 등록된 반려동물의 이름을 부르는 환영 문구를 제공합니다.
* **스탬프 적립:** 상품 주문 시 자동으로 스탬프가 적립되어 혜택을 관리합니다.
* **실시간 알림:** 주문 상태 변경이나 예약 확정 시 Firebase(FCM)를 통해 푸시 알림을 전송합니다.

---

## 💾 시스템 아키텍처 & ERD

### System Architecture
* Android 클라이언트는 RESTful API를 통해 Spring Boot 서버와 통신합니다.
* MediaPipe 모델은 모바일 기기 내에 탑재되어 오프라인 추론을 수행합니다.

### Entity Relationship Diagram (ERD)
* **User - Pet:** 1:N 관계 (한 명의 보호자가 여러 반려동물 등록 가능)
* **Store - Reservation:** 병원/매장과 예약 정보 연동
* **Order - OrderDetail - Product:** 확장성 있는 주문 시스템 설계

---

## 🚀 프로젝트 실행 방법 (Getting Started)

이 프로젝트는 안드로이드 클라이언트, 스프링부트 서버, MySQL 데이터베이스로 구성되어 있습니다.
아래 경로에 위치한 파일들을 사용하여 실행해 주세요.

### 1. 데이터베이스 설정 (Database)
* **파일 위치:** `petcare_box.sql`
* **실행 방법:**
    1. MySQL Workbench 또는 터미널을 실행합니다.
    2. `petcare_box` 스키마(데이터베이스)를 생성합니다.
    3. 위 경로의 sql 파일을 import 하여 테이블 및 초기 데이터를 생성합니다.

### 2. 서버 실행 (Back-End)
* **폴더 위치:** `SPRING_SERVER\petcarebox_api`
* **실행 방법:**
    1. 프로젝트를 IntelliJ 또는 Eclipse로 엽니다.
    2. `src/main/resources/application.properties`에서 MySQL 접속 정보(URL, ID, PW)를 본인 환경에 맞게 수정합니다.
    3. `PetcareboxApiApplication.java`를 실행합니다. (Port: 8080)

### 3. 안드로이드 앱 실행 (Client)
* **폴더 위치:** `PETCAREBOX`
* **실행 방법:**
    1. Android Studio를 실행하고 `Open`을 눌러 위 폴더를 선택합니다.
    2. 실기기를 연결하고 `Run` 버튼을 누릅니다.

---