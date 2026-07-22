package com.example.myot.chatting.chatroomapi
// com.example.myot.chatting.chatroomapi.ChatRoomApi.kt

import retrofit2.Call
import retrofit2.http.GET

// 8/20 오류 수정 완
interface ChatRoomApi {
    // 채팅방 목록 조회 API
    @GET("/api/chatrooms")
    fun getChatRooms(): Call<ChatRoomListResponse>
}
