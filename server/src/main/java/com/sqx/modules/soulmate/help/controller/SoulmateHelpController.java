package com.sqx.modules.soulmate.help.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.modules.helpCenter.entity.HelpClassify;
import com.sqx.modules.helpCenter.entity.HelpWord;
import com.sqx.modules.helpCenter.service.HelpClassifyService;
import com.sqx.modules.helpCenter.service.HelpWordService;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.help.vo.HelpArticleVO;
import com.sqx.modules.soulmate.help.vo.HelpGroupVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * Soulmate 帮助中心（复用 help_classify / help_word，管理端「帮助中心」可配置）
 */
@RestController
@RequestMapping("/help")
@Api(value = "Soulmate帮助中心", tags = {"Soulmate帮助中心"})
public class SoulmateHelpController {

    @Autowired
    private HelpClassifyService helpClassifyService;
    @Autowired
    private HelpWordService helpWordService;

    @GetMapping("/list")
    @ApiOperation("帮助列表（分类 + 文章）")
    public SoulmateResult<List<HelpGroupVO>> list() {
        List<HelpClassify> classifyList = helpClassifyService.list(
                new QueryWrapper<HelpClassify>().orderByAsc("sort").orderByAsc("help_classify_id"));
        List<HelpGroupVO> groups = new ArrayList<>();
        for (HelpClassify classify : classifyList) {
            HelpGroupVO group = new HelpGroupVO();
            group.setClassifyId(classify.getHelpClassifyId());
            group.setClassifyName(classify.getHelpClassifyName());
            group.setSort(classify.getSort());
            List<HelpWord> words = helpWordService.list(new QueryWrapper<HelpWord>()
                    .eq("help_classify_id", classify.getHelpClassifyId())
                    .orderByAsc("sort")
                    .orderByAsc("help_word_id"));
            List<HelpArticleVO> articles = new ArrayList<>();
            if (words != null) {
                for (HelpWord word : words) {
                    HelpArticleVO article = new HelpArticleVO();
                    article.setId(word.getHelpWordId());
                    article.setTitle(word.getHelpWordTitle());
                    article.setClassifyId(word.getHelpClassifyId());
                    article.setSort(word.getSort());
                    articles.add(article);
                }
            }
            group.setArticles(articles);
            groups.add(group);
        }
        return SoulmateResult.ok(groups);
    }

    @GetMapping("/{id}")
    @ApiOperation("帮助详情")
    public SoulmateResult<HelpArticleVO> detail(@PathVariable("id") Long id) {
        HelpWord word = helpWordService.getById(id);
        if (word == null) {
            return SoulmateResult.error(HttpStatus.SC_NOT_FOUND, "帮助文档不存在");
        }
        HelpArticleVO vo = new HelpArticleVO();
        vo.setId(word.getHelpWordId());
        vo.setTitle(word.getHelpWordTitle());
        vo.setContent(word.getHelpWordContent());
        vo.setClassifyId(word.getHelpClassifyId());
        vo.setSort(word.getSort());
        vo.setCreateTime(word.getCreateTime());
        return SoulmateResult.ok(vo);
    }
}
