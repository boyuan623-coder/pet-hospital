import defaultSettings from '@/settings'

const title = defaultSettings.title || '智慧宠物医院管理系统'

export default function getPageTitle(pageTitle) {
  if (pageTitle) {
    return `${pageTitle} - ${title}`
  }
  return title
}
