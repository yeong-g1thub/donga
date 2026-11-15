
# GitHub Actions Workflow Optimization Report

## 1. 프로젝트 개요

- 프로젝트명: 업적 달성 도우미 (Achievement Tracker)
- 개발 언어: Java, python, ...
- 프레임워크: Spring Boot
- 빌드 도구: Gradle
- CI/CD: GitHub Actions

## 2. Matrix Test

테스트 환경:

- Windows / Java 17
- Windows / Java 21
- macOS / Java 17
- macOS / Java 21

Matrix를 적용하여 총 4가지 환경에서
빌드 및 테스트를 진행.

## 3. Workflow 재사용

Reusable Workflow를 사용하여
공통 CI 작업을 분리.

Composite Action을 사용하여
Java 설치 및 Gradle 설정 과정을 통합.

## 4. 캐싱 성능 비교

| 항목 | 적용 전 | 적용 후 |
|---|---:|---:|
| 1회 실행 | 17 | 16 |
| 2회 실행 | 40 | 17 |
| 3회 실행 | 21 | 19 |
| 평균 | 26 | 17 |

최종 개선률: 34.6%

## 5. 조건부 배포

배포 조건:

- main 브랜치 Push
- src/** 변경
- Gradle 설정 파일 변경

README만 수정하거나 Pull Request가
발생한 경우 배포 작업을 생략하도록 설정.

## 6. 최종 결과

- Matrix 테스트 적용 완료
- Reusable Workflow 적용 완료
- Composite Action 적용 완료
- Gradle 캐싱 적용 완료
- 캐싱 전후 실행 시간 측정 완료
- 조건부 배포 파이프라인 적용 완료
