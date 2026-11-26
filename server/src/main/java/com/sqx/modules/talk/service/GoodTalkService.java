package com.sqx.modules.talk.service;


import com.sqx.modules.talk.entity.GoodTalk;

public interface GoodTalkService {

    GoodTalk saveGoodTalk(GoodTalk goodTalk);

    void deleteGoodTalkById(Long id);


}
