---
name: Student Exam 44858
description: Native Android dish entry form and SQLite dish catalog reproducing Exam 44858 in light and dark modes.
colors:
  page-bg: "#FBF8FF"
  list-page-bg: "#FCF7FF"
  form-card-bg: "#E8E0F0"
  input-bg: "#F3EDF7"
  input-stroke: "#79747E"
  dish-card-bg: "#FFFFFF"
  dish-card-stroke: "#E6E0EC"
  form-title: "#4F378B"
  text-primary: "#1D1B20"
  text-secondary: "#49454F"
  dish-price: "#C62828"
  submit-button-bg: "#5B3FA8"
  submit-button-text: "#FFFFFF"
  cart-button-bg: "#C2410C"
  cart-button-text: "#FFFFFF"
  error-text: "#B3261E"
  night-page-bg: "#141218"
  night-list-page-bg: "#141218"
  night-form-card-bg: "#262130"
  night-input-bg: "#1D1924"
  night-input-stroke: "#938F99"
  night-dish-card-bg: "#1F1B26"
  night-dish-card-stroke: "#383244"
  night-form-title: "#D0BCFF"
  night-text-primary: "#F2ECF9"
  night-text-secondary: "#CAC4D0"
  night-dish-price: "#FF8A80"
  night-submit-button-bg: "#D0BCFF"
  night-submit-button-text: "#251447"
  night-cart-button-bg: "#FB923C"
  night-cart-button-text: "#1F1206"
  night-error-text: "#FFB4AB"
typography:
  form-title:
    fontFamily: sans-serif-medium
    fontSize: 22sp
  dish-title:
    fontFamily: sans-serif-medium
    fontSize: 15sp
  body:
    fontFamily: sans-serif
    fontSize: 14sp
  label:
    fontFamily: sans-serif
    fontSize: 13sp
spacing:
  screen: 16dp
  form-card: 20dp
  dish-card: 12dp
  field: 12dp
rounded:
  form-card: 16dp
  input: 8dp
  dish-card: 12dp
  pill-button: 24dp
elevation:
  dish-card: 2dp
---

## Overview

Window 01 (`MainActivity`) centers a lavender rounded form card (`Nhập thông tin món ăn`) with persistent labels, outlined inputs (`Tên món ăn`, multiline `Mô tả món ăn`, `Giá món ăn`), a full-width purple pill button (`Gửi thông tin`), and a live validation message area. Window 02 (`DishListActivity`) presents a scrollable `RecyclerView` of white dish cards (vector cupcake illustration on the left, title + description + formatted VND price in the middle, orange pill `Thêm vào giỏ` action on the right) above a pinned `Back` button.

## Colors & Accessibility

All surfaces, strokes, text roles, prices, and pill actions use paired `values/colors.xml` and `values-night/colors.xml` tokens maintaining >= 4.5:1 WCAG AA contrast in both light and dark modes. Touch targets on inputs and buttons maintain >= `48dp` height.

## Responsive Behavior

On wide viewports (`w600dp`), the form panel and dish list cap width cleanly (`480dp` form, `640dp` list) while scrolling vertically inside `ScrollView` / `RecyclerView` so 1.4x font scaling never overflows horizontally or clips actions.
