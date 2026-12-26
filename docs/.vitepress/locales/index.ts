import enUS from "./en_US.ts";
import zhCN from "./zh_CN.ts";

export default {
  locales: {
    root: {
      label: "English",
      lang: "en-US",
      ...enUS,
    },
    zh_CN: {
      label: "简体中文",
      lang: "zh-CN",
      link: "/zh_CN/",
      ...zhCN,
    },
  },
};
