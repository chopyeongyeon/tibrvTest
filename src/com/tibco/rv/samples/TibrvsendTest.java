package com.tibco.rv.samples;

import com.tibco.tibrv.*;

/**
 * 특정 주제(subject)로 메시지를 전송하는 테스트 프로그램
 *       
 * @author chopyeongyeon
 */
public class TibrvsendTest {

	/** 서비스 번호를 저장하는 문자열 변수 */
    String service = null;
    
    /** 멀티캐스트 네트워크 주소를 저장하는 문자열 변수 */
    String network = null;
    
    /** rvd 호스트 정보를 저장하는 문자열 변수 */
    String daemon  = null;

    /** 메시지에 사용할 필드명 문자열 변수 */
    String FIELD_NAME = "DATA";

    /**
     * 생성자 - 메시지 전송 테스트 수행
     * 
     * @param args 명령행 인자 배열 (서비스, 네트워크, 데몬 정보, subject, 메세지 내용)
     * 
     * 주요 동작:
     * 1. {@code get_InitParams} 메서드를 통해 {@code args}에서 -service, -network, -daemon 값을 파싱하여 초기화
     * 2. {@code Tibrv.open(Tibrv.IMPL_NATIVE)} 호출로 Tibrv 환경을 네이티브 구현 방식으로 초기화
     * 3. {@code TibrvRvdTransport} 객체를 생성하여 지정된 서비스/네트워크/데몬 설정으로 전송 트랜스포트 구성
     * 4. args에서 지정된 subject로 {@code TibrvMsg} 객체의 전송 주제를 설정
     * 5. 나머지 메시지 문자열을 순회하며 {@code msg.update()}로 메시지 필드를 설정한 후, {@code transport.send()}로 발신
     * 6. 메시지 전송 완료 후 {@code Tibrv.close()} 호출로 환경 정리
     */
    public TibrvsendTest(String args[]) {

    	// 서비스, 네트워크, 데몬 값을 파싱
        int i = get_InitParams(args);
        
        // TIBCO Rendezvous 초기화
        try {
        	Tibrv.open(Tibrv.IMPL_NATIVE);
        } catch (TibrvException e) {
        	
            System.err.println("Failed to open Tibrv in native implementation:");
            e.printStackTrace();
            System.exit(0);
            
        }

        // 전송을 위한 transport 생성
        TibrvTransport transport = null;
        try {
            transport = new TibrvRvdTransport(service,network,daemon);
        } catch (TibrvException e) {
        	
            System.err.println("Failed to create TibrvRvdTransport:");
            e.printStackTrace();
            System.exit(0);
            
        }
        
        // 메시지 객체 생성
        TibrvMsg msg = new TibrvMsg();
        
        // 메시지 전송 대상 주제(subject) 설정
        try {
            msg.setSendSubject(args[i++]);
        } catch (TibrvException e) {
        	
            System.err.println("Failed to set send subject:");
            e.printStackTrace();
            System.exit(0);
            
        }
        
        // 남은 인자들을 메시지 내용으로 반복 전송
        try {

            while (i < args.length) {
            	
                System.out.println("Publishing: subject="+msg.getSendSubject()+
                            " \""+args[i]+"\"");
                msg.update(FIELD_NAME,args[i]);	// 필드에 메시지 값 설정
                transport.send(msg); // 메시지 전송
                i++;
                
            }
            
        } catch (TibrvException e) {
        	
            System.err.println("Error sending a message:");
            e.printStackTrace();
            System.exit(0);
            
        }
        
        // Rendezvous 종료
        try {
            Tibrv.close();
        } catch(TibrvException e) {
        	
            System.err.println("Exception dispatching default queue:");
            e.printStackTrace();
            System.exit(0);
            
        }

    }
    
    /**
     * 커맨드라인 인자에서 -service, -network, -daemon 옵션을 추출하여 필드에 설정하고,
     * 메시지를 전송할 subject 및 message 인자들의 시작 인덱스를 반환
     *
     * @param args 커맨드라인 인자 배열
     * @return subject 및 message 인자의 시작 인덱스
     */
    int get_InitParams(String[] args) {
    	
        int i=0;
        
        while(i < args.length-1 && args[i].startsWith("-")) {
        	
            if (args[i].equals("-service")) {
                service = args[i+1];
                i += 2;
            } else if (args[i].equals("-network")) {
                network = args[i+1];
                i += 2;
            } else if (args[i].equals("-daemon")) {
                daemon = args[i+1];
                i += 2;
            }

        }
        
        return i;
        
    }

    /**
     * 프로그램 시작 지점
     *
     * @param args 커맨드라인 인자
     */
    public static void main(String args[]) {
        new TibrvsendTest(args);
    }

}
