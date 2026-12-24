import { Capacitor } from '@capacitor/core'
import { Share } from '@capacitor/share'

/** True inside the Android app, false on the website. */
export const isNativeApp = (): boolean => Capacitor.isNativePlatform()

/** Android's share sheet: the app's WebView has no navigator.share of its own. */
export async function shareInApp(title: string, text: string): Promise<void> {
  await Share.share({ title, text, dialogTitle: title })
}
