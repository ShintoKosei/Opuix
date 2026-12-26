import { defineConfig } from "vitepress";

export default defineConfig({
  lang: "en-US",
  description:
    "Tactile, warm-paper Compose Multiplatform UI component library with zero Material3 dependencies, dual-axis variable typography, and calibrated spring physics.",
  themeConfig: {
    outline: {
      level: [2, 3],
      label: "On this page",
    },
    editLink: {
      pattern: "https://github.com/ShintoKosei/Opuix/edit/main/docs/:path",
      text: "Edit this page on GitHub",
    },
    footer: {
      message: "Released under the Apache-2.0 License",
      copyright: "Copyright © 2026 ShintoKosei & Opuix contributors",
    },
    nav: [
      { text: "Home", link: "/" },
      { text: "Guide", link: "/guide/getting-started", activeMatch: "/guide/" },
      { text: "Components", link: "/components/", activeMatch: "/components/" },
      { text: "Live Demo", link: "/demo/", target: "_blank" },
      {
        text: "Releases",
        link: "https://github.com/ShintoKosei/Opuix/releases",
      },
    ],
    sidebar: {
      "/guide/": [
        {
          text: "Introduction",
          collapsed: false,
          items: [
            { text: "Getting Started", link: "/guide/getting-started" },
            { text: "Design System & Architecture", link: "/guide/design-system" },
          ],
        },
      ],
      "/components/": [
        {
          text: "Component Catalog",
          collapsed: false,
          items: [{ text: "Overview (40+ Components)", link: "/components/" }],
        },
      ],
    },
  },
});
