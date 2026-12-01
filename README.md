# SA4 learning platform: Software Atelier 4, USI

A web platform where teachers organise courses into topics, upload material and publish exercises, and students practise, see their attempts and statistics, and ask an **AI assistant** about the material. Built by Team 4 ("The Banana Peel") in Software Atelier 4 at USI (spring 2025), in Scrum batches with user stories, merge requests and a GitLab CI pipeline.

**Team:** Patrick Magnani, Frantisek Vlcek, Matthias Rota, Akankshya Ingale, Xiaozihan Wang, Xuanlin, Mateusz Cupryniak, Xiao Ling, Yujia Wang, Artem Petrov and others.

**My part:** about 155 commits (3rd on the team), mostly in the backend:
- **User & statistics:** the `User` model, user creation, and the `/me/profile` endpoint with per-exercise statistics
- **AI answers:** thumbs-up/down ratings of AI responses, blocking duplicate votes from the same user, and logging when the AI call fails
- **Testing & quality:** unit tests for the attempt, topic, user, material, statistics and AI services and controllers; fixing SonarQube code smells and technical debt; Spotless formatting in the pipeline
- **Documentation:** Javadoc across all controllers, models, repositories, services and DTOs
- **Deployment:** the GitLab CI/CD configuration for deploying the frontend

## Features
- Teachers: topics and subtopics, material upload, exercises (multiple choice, true/false, short and open answers), publishing schedule, feedback, class statistics
- Students: practising exercises, attempt history, practice calendar, profile with statistics
- AI assistant on course material (local LLM via Spring AI + Ollama), with public answers that others can rate
- Login with OAuth2, search across topics and material

## Repository
- `frontend/`: Vue 3, Vue Router, Pinia, Chart.js
- `backend/`: Spring Boot, MongoDB, Spring Security (OAuth2), Spring AI (Ollama), JUnit + JaCoCo, Spotless, SonarQube, Docker

This repo combines the team's two GitLab repositories (frontend and backend), with every branch and everyone's commits; the `frontend/*` and `backend/*` branches are the originals. Before publishing, I removed a committed `.env` file and replaced database credentials, OAuth client values and initial passwords in the history with placeholders.

`Java` · `Spring Boot` · `MongoDB` · `Vue 3` · `Spring AI` · `GitLab CI` · `Docker` · `Scrum`
