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

#### 초기 비밀번호는 왜 필요한가?

처음 접속하면 **Unlock Jenkins** 화면이 나온다. Jenkins는 빈 저장 공간에서 초기화될 때 임시 관리자 비밀번호를 생성한다. 위 명령에서 `docker exec`는 실행 중인 컨테이너 안에서 명령을 실행하고, `cat`은 비밀번호 파일의 내용을 읽는다. 브라우저에 그 값을 입력하면 첫 관리자 설정을 진행할 수 있다. 명령은 학습 기록에 남겨도 되지만, 출력된 비밀번호는 개인 값이므로 공개 커밋이나 화면 캡처에서 제외한다.

#### Install suggested plugins를 누르면 무엇이 설치되나?

플러그인은 Jenkins에 기능을 추가하는 확장 프로그램이다. **Install suggested plugins**를 누르면 Jenkins가 흔히 쓰이는 기능을 모아 둔 추천 목록과 각 기능에 필요한 다른 플러그인을 내려받아 현재 Jenkins에 설치한다. [Jenkins 초기 설정 가이드](https://www.jenkins.io/doc/book/installing/docker/#customizing-jenkins-with-plugins)

1편에서 바로 쓸 기능은 두 가지다.

- **Pipeline**은 **New Item → Pipeline** 작업을 만들고, `Jenkinsfile`에 적은 `Hello` 단계를 실행하게 해 준다.
- **Git**은 Jenkins가 지정한 저장소에서 코드를 가져오게 해 준다. 설치 후 작업 설정에 저장소 주소와 브랜치를 입력해야 어느 코드를 가져올지 정해진다.

이 실습에서는 추천 설치를 선택하면 된다. 설치한 항목은 나중에 **Manage Jenkins → Plugins → Installed plugins**에서 확인할 수 있다. 이어서 만드는 관리자 계정은 내 Jenkins 관리 화면에 로그인할 때 쓴다. [플러그인 관리 가이드](https://www.jenkins.io/doc/book/managing/plugins/)

#### PC나 컨테이너를 껐다 켜도 ‘첫 실행’인가?

여기서 ‘첫 실행’은 **Jenkins가 비어 있는 저장 공간을 처음 사용하는 때**다. 위 실행 명령의 `-v jenkins_practice_home:/var/jenkins_home`은 설정, 계정, 작업, 빌드 기록이 쌓이는 컨테이너 경로를 `jenkins_practice_home`이라는 Docker 볼륨에 연결한다.

| 어떤 상태에서 다시 켰나? | 무엇이 보이나? |
| --- | --- |
| 초기 설정을 마친 뒤 같은 볼륨으로 시작 | 기존 계정과 작업을 그대로 사용한다. PC 재부팅 후 컨테이너가 멈춰 있으면 Docker Desktop을 켜고 `docker start jenkins-practice`로 시작한다. |
| 잠금 해제 화면에서 멈춘 뒤 같은 볼륨으로 시작 | 잠금 해제 화면에서 위 명령으로 기존 초기 비밀번호를 읽어 이어간다. |
| 컨테이너를 새로 만들고 기존 볼륨을 다시 연결 | 기존 볼륨에 저장된 설정 상태에서 이어간다. |
| 새 빈 볼륨을 연결해 시작 | 별도의 Jenkins 환경으로 초기화되어 새 초기 비밀번호가 생성된다. |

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

#### 실제 빌드 #1에서 무슨 일이 일어났나?

`jenkins-practice`는 저장해 둔 작업의 이름이고, `#1`은 그 작업을 처음 실행했을 때 붙은 번호다. **Build Now**를 누르자 Jenkins가 작업 설정의 **Script** 칸에 저장한 코드를 실행했다. 이번 코드에서 실제로 시킨 일은 콘솔에 한 줄을 출력하는 것이었다.

| 콘솔에서 본 내용 | 코드 또는 동작과의 연결 |
| --- | --- |
| `Started by user …` | 로그인한 사용자가 수동으로 실행했다. |
| `Running on Jenkins in /var/jenkins_home/workspace/jenkins-practice` | `agent any`에 따라 실행할 곳을 배정받았다. 표시된 경로는 이번 작업에 할당된 컨테이너 안의 작업 폴더다. |
| `[Pipeline] { (Hello)` | `stage('Hello')`로 이름 붙인 단계에 들어갔다. |
| `[Pipeline] echo` 다음 줄의 `Hello Jenkins v1` | 첫 줄은 Jenkins가 실행한 단계의 종류이고, 두 번째 줄은 우리가 적은 메시지다. |
| `Finished: SUCCESS` | 정의한 단계가 오류 없이 끝났다. |

빌드 기록에서 **성공의 의미는 그때 정의한 작업에 달려 있다**. #1에서 확인한 것은 메시지 출력이다. GitHub에서 코드를 가져오는 과정은 3단계에서, 테스트와 패키징은 2편에서 직접 확인한다.

### 3. Jenkins 작업에 GitHub의 Jenkinsfile 연결하기

1. 첫 빌드에서 실행한 스크립트를 저장소 최상위 폴더에 `Jenkinsfile`이라는 이름으로 저장하고 GitHub의 `main` 브랜치에 올린다.
2. Jenkins에서 기존 **jenkins-practice → Configure → Pipeline**을 연다. **Definition**을 `Pipeline script`에서 `Pipeline script from SCM`으로 변경한다. SCM은 Git과 같은 버전 관리 시스템을 뜻한다. 이 설정을 선택하면 작업을 실행할 때 Jenkins가 지정된 저장소에서 파이프라인 정의를 읽는다.
3. 다음 값을 입력하고 **Save**를 누른다.

| 설정 | 실습에서 사용한 값 | Jenkins에 알려 주는 내용 |
| --- | --- | --- |
| SCM | `Git` | 저장소에 접근할 때 Git을 사용한다. |
| Repository URL | `https://github.com/dpyorang/jenkins-practice.git` | 파이프라인 파일을 찾을 저장소 주소다. |
| Credentials | `- none -` | 이 공개 저장소는 인증 없이 읽을 수 있다. 비공개 저장소라면 읽기 권한이 있는 자격 증명을 선택한다. |
| Branch Specifier | `*/main` | 원격 저장소의 `main` 브랜치를 사용한다. |
| Script Path | `Jenkinsfile` | 선택한 브랜치의 저장소 루트를 기준으로 파일을 찾는다. 이 실습에서는 파일이 루트에 있다. |

#### 실제 빌드 #2에서 GitHub 연결 확인

작업 화면에서 **지금 빌드 → #2 → Console Output**을 열었다. 화면에 입력한 스크립트와 GitHub의 파일 모두 같은 문구를 출력하므로, 연결 여부는 콘솔 앞부분의 Git 로그로 확인했다.

| 빌드 #2에서 확인한 로그 | 의미 |
| --- | --- |
| `Obtained Jenkinsfile from git` | Jenkins가 Git 저장소에서 파이프라인 정의를 읽었다. |
| `Checking out Revision 12d062f… (refs/remotes/origin/main)` | 작업 공간에 가져온 소스가 어느 브랜치의 어느 커밋인지 확인할 수 있다. |
| `Hello Jenkins v1` · `Finished: SUCCESS` | GitHub에 저장한 Hello 단계가 실행되어 성공했다. |

### 4. GitHub 변경이 반영되는지 확인

`Jenkinsfile`의 `v1`을 `v2 by github`로 바꾸고 `main`에 푸시한다. Jenkins에서 **Build Now**를 누르고 콘솔에 `Hello Jenkins v2 by github`가 나오는지 확인한다. 이 실습에서 푸시는 파일 변경을 GitHub에 올리고, **Build Now**는 Jenkins 실행을 시작한다.

#### 실제 빌드 #3에서 확인한 변경

GitHub `main`의 [문구 변경 커밋](https://github.com/dpyorang/jenkins-practice/commit/0738f8635675cfbd6abc8a9e2cc8d911476180aa)에서 `echo`의 메시지를 `Hello Jenkins v1`에서 `Hello Jenkins v2 by github`로 바꿨다. 기존 Jenkins 작업에서 **지금 빌드**를 눌렀다.

- **어느 코드를 실행했나?** 콘솔의 `Checking out Revision`에 표시된 커밋이 `0738f86`로 시작해 GitHub의 변경 커밋과 일치했다.
- **무엇이 달라졌나?** #2는 `Hello Jenkins v1`, #3은 `Hello Jenkins v2 by github`를 출력했다. #3의 최종 결과는 `Finished: SUCCESS`였다.

### 1편 정리 · 세 번의 빌드에서 배운 점

| 빌드 | 이번에 바꾼 것 | 확인한 결과 |
| --- | --- | --- |
| #1 | Jenkins 화면의 Script 칸에 `echo`를 작성했다. | `Hello Jenkins v1` 출력으로 첫 수동 실행을 확인했다. |
| #2 | 같은 작업의 Definition을 바꿔 GitHub의 `Jenkinsfile`을 연결했다. | 출력은 #1과 같았고, `Obtained Jenkinsfile from git` 로그로 파일을 읽은 위치를 확인했다. |
| #3 | GitHub의 `Jenkinsfile`에서 출력 문구 한 줄을 수정했다. | Jenkins 설정을 다시 편집하지 않아도 새 커밋의 `Hello Jenkins v2 by github`가 출력됐다. |

세 번 모두 실행을 시작한 건 **지금 빌드** 버튼이었다. GitHub에 푸시하면 다음 빌드가 읽을 코드가 바뀌고, 버튼을 누르면 Jenkins가 그 코드를 읽어 실행한다.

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
