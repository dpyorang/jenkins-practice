# 3편 · GitHub 푸시로 실행하고 검증한 페이지 배포하기

실습 서버를 마련한 뒤 진행한다. 목표는 `main`에 푸시한 커밋이 Jenkins 빌드로 이어지고, 테스트를 통과한 페이지가 브라우저에 표시되는 흐름을 확인하는 것이다.

## 1. 서버에서 수동 빌드 먼저 확인

1. 서버의 Jenkins에 1편과 같은 **Pipeline script from SCM** 작업을 만들고 저장소의 `*/main`을 지정한다. Linux 실행 환경에 2편과 같은 JDK 21을 준비한다.
2. **Build Now**로 2편의 테스트와 패키징이 통과하는지 확인한다. 여기까지 성공하면 다음 단계에서 웹훅 전달 문제를 따로 확인할 수 있다.
3. 웹훅과 정적 파일 배포를 눈으로 확인하기 위해 저장소 루트에 `index.html`을 추가한다. 예를 들어 `<h1>release-1</h1>` 한 줄로 시작할 수 있다.
4. 아래 배포 예제에서는 웹 서버가 읽는 실습 전용 디렉터리를 Jenkins 실행 환경의 `/srv/jenkins-practice-site`와 공유한다고 가정한다. Jenkins가 컨테이너 안에서 실행된다면 호스트의 웹 디렉터리를 이 경로에 마운트하고 실행 계정에 쓰기 권한을 준다. 웹 서버에서는 이 디렉터리의 `index.html`을 볼 수 있게 설정한다.

## 2. GitHub 푸시를 실행 조건으로 연결

1. Jenkins에 **GitHub** 플러그인이 설치돼 있는지 확인한다. 작업 설정의 **Build Triggers**에서 **GitHub hook trigger for GITScm polling**을 선택하고 저장한다.
2. GitHub 저장소의 **Settings → Webhooks → Add webhook**으로 이동한다. Payload URL은 GitHub에서 도달할 수 있는 Jenkins 기본 HTTPS 주소에 `/github-webhook/`을 붙인다. Content type은 `application/json`, 이벤트는 **Just the push event**로 설정한다.
3. `index.html` 본문을 변경해 `main`에 푸시한다. GitHub의 **Recent Deliveries**에서 push 요청의 응답을 확인하고 Jenkins에서 새 빌드의 커밋을 대조한다. 응답이 성공이어도 빌드가 없다면 작업의 트리거, 저장소 주소, 대상 브랜치를 확인한다.

## 3. 배포 단계 연결

2편의 `Jenkinsfile`에서 `stages` 안의 `Package JAR` 다음에 아래 단계를 추가한다. 이 예제는 2편의 배송비 테스트와 JAR 생성이 통과한 뒤 별도의 실습용 HTML을 게시한다. 대상 브랜치는 1단계에서 작업 설정으로 제한했다.

```groovy
stage('Deploy') {
    steps {
        sh 'cp index.html /srv/jenkins-practice-site/index.html'
    }
}
```

## 4. 정상 배포와 실패한 배포 비교

- **정상 변경** — 페이지 본문에 `release-1`을 넣어 푸시한다. 자동 실행된 빌드의 Deploy 성공과 실습 페이지의 문구를 확인한다.
- **실패 변경** — 본문을 `release-2`로 바꾸면서 배송비 조건을 `> 30_000`으로 바꿔 경계값 테스트를 실패시킨다. Test 실패, Deploy 건너뜀, 브라우저에 남은 `release-1`을 확인한다.
- **복구 변경** — 배송비 조건을 `>= 30_000`으로 복구하고 푸시한다. 배포 후 페이지를 새로고침해 `release-2`를 확인한다.

## 블로그에 남길 기록

한 번의 푸시를 골라 커밋 ID, 웹훅 전달 시각, Jenkins 빌드 번호, 페이지에 표시된 문구를 연결해 기록한다. 실패한 푸시에서도 이전 페이지가 유지된 이유를 단계 실행 순서로 설명하면 이번 편을 마친다.

[Jenkins GitHub 플러그인 가이드](https://plugins.jenkins.io/github/)

[전체 학습 계획으로 돌아가기](../README.md)
