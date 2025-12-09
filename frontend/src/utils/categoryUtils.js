export const translateCategory = (categoryName, t) => {
  if (!categoryName) return '';

  const translationKey = `categories.${categoryName}`;
  const translated = t(translationKey);

  return translated === translationKey ? categoryName : translated;
};

