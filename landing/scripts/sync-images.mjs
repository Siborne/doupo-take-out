import { copyFileSync, existsSync, mkdirSync, readFileSync } from 'node:fs'
import { dirname, join, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const landingDir = resolve(dirname(fileURLToPath(import.meta.url)), '..')
const repoRoot = resolve(landingDir, '..')
const sourceDir = join(repoRoot, 'images')
const publicDir = join(landingDir, 'public')

const screenshots = [
  '1.png',
  '2.png',
  '3.png',
  '1.workSpace.png',
  '2.dateView.png',
  '3.orderManger.png',
  '4.stemalManger.png',
  '5.dishManger.png',
  '6.manger.png',
  '7.addDishOrSteaml.png',
  '8.employeeManger.png',
  '9.shopStatusManger.png'
]

const logos = ['logo_color.png', 'logo_dark.png', 'logo_write.png', 'logoAndTitle.png']

function sync(files, targetDir) {
  mkdirSync(targetDir, { recursive: true })
  let copied = 0

  for (const file of files) {
    const source = join(sourceDir, file)
    const target = join(targetDir, file)

    if (!existsSync(source)) {
      console.warn(`[sync-images] missing source: images/${file}`)
      continue
    }

    if (existsSync(target) && readFileSync(source).equals(readFileSync(target))) {
      continue
    }

    copyFileSync(source, target)
    copied += 1
    console.log(`[sync-images] updated ${targetDir === publicDir ? '' : 'images/'}${file}`)
  }

  console.log(`[sync-images] ${targetDir === publicDir ? 'logos' : 'images'}: ${copied} updated`)
}

sync(screenshots, join(publicDir, 'images'))
sync(logos, publicDir)
