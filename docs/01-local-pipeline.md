# 1편 · 로컬 Jenkins에서 GitHub의 Jenkinsfile 실행하기

이번 편에서는 같은 문구를 먼저 Jenkins 화면의 스크립트로 출력하고, 이어서 GitHub에 저장된 스크립트로 출력한다. 두 번째 커밋에서 문구를 바꾸면 Jenkins가 어느 파일을 읽었는지 확인할 수 있다.

### 1. Docker로 Jenkins 실행

Windows에서 Docker Desktop을 켠 뒤 PowerShell에서 실행한다. 내 PC의 8090 포트를 컨테이너의 8080 포트에 연결하고, Jenkins 설정과 빌드 기록은 Docker 볼륨에 저장한다.

```powershell
docker pull jenkins/jenkins:lts-jdk21
docker run -d --name jenkins-practice -p 127.0.0.1:8090:8080 -v jenkins_practice_home:/var/jenkins_home jenkins/jenkins:lts-jdk21
```

브라우저에서 [Jenkins 관리 화면](http://localhost:8090)을 연다. 초기 비밀번호는 아래 명령으로 확인한다. 화면에서 비밀번호를 입력한 뒤 **Install suggested plugins**를 선택하고 관리자 계정을 만든다.

```powershell
docker exec jenkins-practice cat /var/jenkins_home/secrets/initialAdminPassword
```

### 2. Jenkins 화면에서 첫 Pipeline 실행

**New Item → Pipeline**에서 `jenkins-practice` 작업을 만들고 **Pipeline script**에 아래 코드를 붙여 넣는다. **Build Now → Console Output**에서 `Hello Jenkins v1`과 `Finished: SUCCESS`를 확인한다.

```groovy
pipeline {
    agent any

    stages {
        stage('Hello') {
            steps {
                echo 'Hello Jenkins v1'
            }
        }
    }
}
```

### 3. GitHub 저장소 연결

위 코드를 저장소 루트의 `Jenkinsfile`로 저장하고 GitHub의 `main`에 올린다. Jenkins 작업에서 **Configure → Pipeline**을 열어 아래 값을 설정한다.

| 항목 | 값 |
| --- | --- |
| Definition | `Pipeline script from SCM` |
| SCM | `Git` |
| Repository URL | Jenkins 학습용 GitHub 저장소의 HTTPS 주소 |
| Branch Specifier | `*/main` |
| Script Path | `Jenkinsfile` |

비공개 저장소라면 Jenkins에 저장소 읽기용 자격 증명을 추가한다. 저장 후 **Build Now**로 `v1`이 출력되는지 확인한다.

### 4. GitHub 변경이 반영되는지 확인

`Jenkinsfile`의 `v1`을 `v2`로 바꾸고 `main`에 푸시한다. Jenkins에서 **Build Now**를 누르고 콘솔에 `Hello Jenkins v2`가 나오는지 확인한다. 이 실습에서 푸시는 파일 변경을 GitHub에 올리고, **Build Now**는 Jenkins 실행을 시작한다.

### 막히는 지점 확인

- 관리 화면이 열리지 않으면 `docker ps -a --filter name=jenkins-practice`로 상태를 본다. 이미 만든 컨테이너가 중지 상태라면 `docker start jenkins-practice`으로 다시 시작한다.
- 화면에 입력한 스크립트는 성공했는데 SCM 실행만 실패한다면 빌드 로그에서 저장소 주소, `main` 브랜치, `Jenkinsfile` 경로 중 어디에서 실패했는지 확인한다.

### 블로그에 남길 기록

- Docker 이미지 태그와 Jenkins 실행 환경
- **Pipeline script**와 **Pipeline script from SCM**으로 실행한 과정
- GitHub에 연결한 뒤의 `v1`과 `v2` 콘솔 출력 및 `v2` 커밋 링크
- 문제가 있었다면 증상, 확인한 로그, 해결 방법

[Jenkins Docker 설치 가이드](https://www.jenkins.io/doc/book/installing/docker/) · [Jenkinsfile 가이드](https://www.jenkins.io/doc/book/pipeline/jenkinsfile/)

[전체 학습 계획으로 돌아가기](../README.md)
