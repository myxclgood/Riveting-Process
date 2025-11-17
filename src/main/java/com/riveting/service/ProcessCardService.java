package com.riveting.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.riveting.entity.ProcessCard;
import com.riveting.mapper.ProcessCardMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ProcessCardService extends ServiceImpl<ProcessCardMapper, ProcessCard> {

    public boolean publish(Long id) {
        ProcessCard card = this.getById(id);
        if (card == null) {
            log.error("工艺卡不存在: id={}", id);
            return false;
        }
        
        card.setStatus(3);
        boolean success = this.updateById(card);
        
        if (success) {
            log.info("工艺卡发布成功: id={}, cardCode={}", id, card.getCardCode());
        }
        
        return success;
    }
}
