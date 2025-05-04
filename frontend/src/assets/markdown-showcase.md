# Markdown Renderer Showcase

> A comprehensive demonstration of supported features

## Text Formatting

Basic text formatting includes:

-   **Bold text** and **another bold**
-   _Italic text_ and _another italic_
-   **_Bold and italic_** together
-   ~~Strikethrough text~~
-   `Inline code` formatting

## Useful External Resources

-   [MDN Web Docs](https://developer.mozilla.org) - Comprehensive web development documentation
-   [Vue.js Documentation](https://vuejs.org/) - Official Vue.js framework documentation
-   [GitHub Markdown Guide](https://docs.github.com/en/get-started/writing-on-github/getting-started-with-writing-and-formatting-on-github/basic-writing-and-formatting-syntax) - Complete markdown syntax guide
-   [Stack Overflow](https://stackoverflow.com) - Developer Q&A platform
-   [DevDocs](https://devdocs.io) - Fast documentation browser for multiple technologies

## Code Blocks with Syntax Highlighting

Here's a JavaScript example:

```javascript
function greet(name) {
    console.log(`Hello, ${name}!`);
    return {
        message: "Greeting sent",
        timestamp: new Date(),
    };
}

// Call the function
greet("User");
```

Python example with highlighting:

```python
class Animal:
    def __init__(self, name):
        self.name = name

    def speak(self):
        raise NotImplementedError("Subclass must implement")

class Dog(Animal):
    def speak(self):
        return f"{self.name} says Woof!"
```

## Tables with Theme Switching

| Feature    | Description                   | Status |
| ---------- | ----------------------------- | ------ |
| Tables     | Support for formatted tables  | ✅     |
| Themes     | Multiple table themes         | ✅     |
| Responsive | Tables adapt to screen size   | ✅     |
| Scrolling  | Horizontal scroll on overflow | ✅     |

## Math Equations

Inline math: $E = mc^2$

Block math:

$$
\frac{-b \pm \sqrt{b^2 - 4ac}}{2a}
$$

## Lists

### Unordered Lists

-   Main item 1
    -   Sub item 1.1
    -   Sub item 1.2
-   Main item 2
    -   Mixed bullet
    *   Another style

### Ordered Lists

1. First step
2. Second step
    1. Sub-step 2.1
    2. Sub-step 2.2
3. Third step

## Blockquotes

> Simple blockquote
> Multiple lines

> Nested blockquotes
>
> > Deeper level
> >
> > > Even deeper

## Links and Images

[Link to GitHub](https://github.com)

![Sample Image](https://picsum.photos/600/400)

## Task Lists

-   [x] Completed task
-   [ ] Pending task
-   [x] Another done task
-   [ ] Future task

## Horizontal Rules

Three different styles:

---

---

---

## Custom Features

### Collapsible Sections

<details>
<summary>Click to expand</summary>

This content is hidden by default.

-   Can contain lists
-   And other markdown
-   Very useful!
</details>

### Definition Lists

Term 1
: Definition 1

Term 2
: Definition 2
: Another definition

## Footnotes

Here's a sentence with a footnote[^1].

[^1]: And here's the footnote content.

## Special Characters

Copyright © 2023
Registered ®
Trademark ™
Euro € Symbol
