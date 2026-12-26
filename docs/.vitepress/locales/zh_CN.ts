import { defineConfig } from "vitepress";

export default defineConfig({
  lang: "zh-CN",
  description:
    "零 Material3 依赖的暖纸美学 Compose Multiplatform 组件库 —— 内置双轴可变排版体系、OKLCH 莫奈动态色板与 120Hz 阻尼弹簧动效。",
  themeConfig: {
    outline: {
      level: [2, 3],
      label: "页面导航",
    },
    langMenuLabel: "多语言",
    returnToTopLabel: "回到顶部",
    sidebarMenuLabel: "菜单",
    darkModeSwitchLabel: "主题外观",
    lightModeSwitchTitle: "切换到浅色模式",
    darkModeSwitchTitle: "切换到深色模式",
    skipToContentLabel: "跳转到正文",
    lastUpdated: {
      text: "最后更新于",
    },
    docFooter: {
      prev: "上一页",
      next: "下一页",
    },
    editLink: {
      pattern: "https://github.com/ShintoKosei/Opuix/edit/main/docs/:path",
      text: "在 GitHub 上编辑此页",
    },
    footer: {
      message: "基于 Apache-2.0 许可证开源发布",
      copyright: "版权所有 © 2026 ShintoKosei & Opuix 贡献者",
    },
    nav: [
      { text: "首页", link: "/zh_CN/" },
      {
        text: "指南",
        link: "/zh_CN/guide/getting-started",
        activeMatch: "/zh_CN/guide/",
      },
      {
        text: "组件库",
        link: "/zh_CN/components/",
        activeMatch: "/zh_CN/components/",
      },
      { text: "在线演示", link: "/demo/", target: "_blank" },
      {
        text: "下载与发布",
        link: "https://github.com/ShintoKosei/Opuix/releases",
      },
    ],
    sidebar: {
      "/zh_CN/guide/": [
        {
          text: "入门与架构",
          collapsed: false,
          items: [
            { text: "快速开始", link: "/zh_CN/guide/getting-started" },
            { text: "设计体系与令牌架构", link: "/zh_CN/guide/design-system" },
          ],
        },
      ],
      "/zh_CN/components/": [
        {
          text: "组件总览",
          collapsed: false,
          items: [{ text: "40+ 组件目录", link: "/zh_CN/components/" }],
        },
      ],
    },
  },
});
