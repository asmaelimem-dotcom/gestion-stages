export const pageHead = (title: string, description: string) => () => ({
  meta: [
    { title: `${title} — DevTec Stages` },
    { name: "description", content: description },
    { property: "og:title", content: `${title} — DevTec Stages` },
    { property: "og:description", content: description },
    { property: "og:type", content: "website" },
    { name: "twitter:card", content: "summary" },
  ],
});
