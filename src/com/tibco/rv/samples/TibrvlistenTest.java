package com.tibco.rv.samples;

import com.tibco.tibrv.*;
import java.util.Date;

/**
 * Log 시뮬레이터에서 발송한 데이터 수신 받는 클래스
 * 
 * @author chopyeongyeon
 */
public class TibrvlistenTest implements TibrvMsgCallback {
	
	/** 서비스 번호를 저장하는 문자열 변수 */
    String service = null;
    
    /** 멀티캐스트 네트워크 주소를 저장하는 문자열 변수 */
    String network = null;
    
    /** rvd 호스트 정보를 저장하는 문자열 변수 */
    String daemon  = null;

    /**
     * 생성자 - 명령행 인자를 받아 초기 설정을 수행함
     * 
     * @param args 명령행 인자 배열 (서비스, 네트워크, 데몬 정보 및 subject 리스트)
     * 
     * 주요 동작:
     * 1. get_InitParams 메서드를 통해 args에서 파라미터 분석 및 초기화
     * 2. Tibrv 환경을 네이티브 구현 방식으로 오픈
     * 3. TibrvTransport 객체(TibrvRvdTransport) 생성 - 서비스, 네트워크, 데몬 설정 사용
     * 4. subject 리스트를 순회하며 각각에 대해 TibrvListener 등록 (메시지 수신 대기)
     * 5. 무한 루프 내에서 이벤트 큐(dispatcher)의 dispatch 메서드를 호출해 메시지 대기 및 처리
     */
    public TibrvlistenTest(String[] args) {
    	
        int i = get_InitParams(args);

        try {
            Tibrv.open(Tibrv.IMPL_NATIVE);
        } catch (TibrvException e) {
            e.printStackTrace();
            System.exit(0);
        }

        TibrvTransport transport = null;
        
        try {
            transport = new TibrvRvdTransport(service, network, daemon, null);
        } catch (TibrvException e) {
            e.printStackTrace();
            System.exit(0);
        }

        // args의 나머지 항목(subject 리스트) 각각에 대해 리스너 등록
        while (i < args.length) {
            try {
                new TibrvListener(Tibrv.defaultQueue(), this, transport, args[i], null);
                System.err.println("Listening on: " + args[i]);
            } catch (TibrvException e) {
                e.printStackTrace();
                System.exit(0);
            }
            i++;
        }
        
        // 이벤트 큐를 무한 디스패치 하며 메시지 수신 대기
        while (true) {
            try {
                Tibrv.defaultQueue().dispatch();
            } catch (TibrvException | InterruptedException e) {
                e.printStackTrace();
                System.exit(0);
            }
        }
        
    }

    /**
     * 메시지 수신 콜백 메서드
     * 
     * @param listener 메시지를 수신한 리스너 객체
     * @param msg 수신된 메시지 객체
     * 
     * 수신된 메시지의 송신 주제(subject)와 메시지를 출력
     */
    public void onMsg(TibrvListener listener, TibrvMsg msg) {
        System.out.println(new Date() + ": subject=" + msg.getSendSubject() + ", message=" + msg.toString());
    }
    
    /**
     * 명령행 인자에서 -service, -network, -daemon 파라미터 값을 추출하는 메서드
     * 
     * @param args 명령행 인자 배열
     * @return subject 리스트가 시작되는 인덱스
     *
     * 각 옵션에 맞는 값들을 멤버 변수 service, network, daemon 에 할당
     * 옵션 이외의 인자부터는 subject 리스트로 간주
     */
    int get_InitParams(String[] args) {
        int i=0;
        while (i < args.length - 1 && args[i].startsWith("-")) {
            switch (args[i]) {
                case "-service": service = args[i+1]; i += 2; break;
                case "-network": network = args[i+1]; i += 2; break;
                case "-daemon": daemon = args[i+1]; i += 2; break;
            }
        }
        return i;
    }
	
    /**
     * 메인 클래스
     * 
     * @param args 명령행에서 전달된 인자 배열.
     */
	public static void main(String[] args) {
		// TibrvlistenTest 클래스의 인스턴스를 생성하면서 명령행 인자를 전달
	    // 프로그램 실행 로직은 TibrvlistenTest 내부에서 처리됨
		new TibrvlistenTest(args);
	}

}
