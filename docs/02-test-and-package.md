# 2편 · 테스트 실패와 결과물 보관

1편에서 만든 Pipeline 작업과 **Build Now**를 그대로 사용한다. 이번에는 콘솔에 문구를 출력하던 단계를 실제 검사와 패키징 단계로 바꾼다.

## 1. 검사할 페이지 준비

저장소 루트에 `index.html`을 만들고 다음 내용을 저장한다. 이 실습의 검사 조건은 제목 태그 한 줄이 지정한 문자열과 일치하는 것이다.

```html
<!doctype html>
<html lang="ko">
<head>
  <meta charset="utf-8">
  <title>Jenkins Practice</title>
</head>
<body>
  <h1>첫 번째 배포 연습</h1>
</body>
</html>
```

## 2. Test와 Package 단계 작성

1편의 `Jenkinsfile`을 아래 내용으로 바꾼다. 예제는 1편의 Linux 컨테이너에서 실행하며, ZIP 생성에는 이미지의 JDK에 포함된 `jar` 명령을 사용한다.

```groovy
pipeline {
    agent any

    stages {
        stage('Test') {
            steps {
                sh '''
                    if ! grep -Fq '<title>Jenkins Practice</title>' index.html; then
                        echo 'Expected page title: Jenkins Practice'
                        exit 1
                    fi
                '''
            }
        }

        stage('Package') {
            steps {
                sh 'jar --create --file site.zip --no-manifest index.html'
                archiveArtifacts artifacts: 'site.zip'
            }
        }
    }
}
```

`exit 1`을 받으면 Jenkins의 셸 단계가 실패한다. 성공하면 다음 단계에서 `site.zip`을 만들고, `archiveArtifacts`가 해당 빌드 번호에 파일을 보관한다.

## 3. 세 번 실행해 결과 비교

| 실행 | 푸시할 변경 | Build Now 후 확인할 결과 |
| --- | --- | --- |
| 정상 | 위의 두 파일 추가 | 두 단계가 성공한다. 빌드 상세 화면에서 ZIP을 받아 안의 HTML을 연다. |
| 실패 | HTML의 제목만 `Broken`으로 변경 | 콘솔에 기대한 제목이 표시되고 Package 단계가 건너뛰어진다. |
| 복구 | 제목을 `Jenkins Practice`으로 복구 | 새 빌드에 ZIP이 생성되고 실패했던 빌드의 기록도 다시 볼 수 있다. |

## 블로그에 남길 기록

세 번의 빌드 번호와 커밋을 순서대로 적는다. 실패 빌드에서 어떤 명령이 종료 코드 1을 반환했는지, 복구한 빌드의 ZIP에 어떤 파일이 들어 있는지 설명하면 이번 편을 마친다.

[Jenkins 결과물 보관 문서](https://www.jenkins.io/doc/pipeline/steps/core/#archiveartifacts-archive-the-artifacts)

[전체 학습 계획으로 돌아가기](../README.md)
