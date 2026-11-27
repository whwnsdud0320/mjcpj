package main;

import mjcpjpos.posRun;

public class main {

	public static void main(String[] args) {
		System.out.println("실행되지 않으면 DBConnection.java 에 DB 정보 입력");
		System.out.println("실행되지 않으면 DB 테이블 db 폴더에 있는거 복사 및 생성 필요");
		System.out.println("POS기 실행중");
		posRun posrun = new posRun();
		
		posrun.posRun();
		System.out.println("POS기 실행완료");

	}

}
