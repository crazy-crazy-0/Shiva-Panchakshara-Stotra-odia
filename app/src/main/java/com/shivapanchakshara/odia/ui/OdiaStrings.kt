package com.shivapanchakshara.odia.ui

/**
 * Every user-facing string, in Odia. Kept in one place so nothing English can leak
 * into the UI by accident.
 */
object OdiaStrings {

    const val AppTitle = "ଶିଵ ପଞ୍ଚାକ୍ଷର ସ୍ତୋତ୍ରମ୍"
    const val Author = "ଆଦି ଶଙ୍କରାଚାର୍ଯ୍ୟ"
    const val LanguageLabel = "ଓଡ଼ିଆ ପାଠ"

    const val StartReading = "ପାଠ ଆରମ୍ଭ କରନ୍ତୁ"
    const val ReadWithMeaning = "ଅର୍ଥ ସହିତ ପଢ଼ନ୍ତୁ"
    const val ListenAndRead = "ଶୁଣି ଶୁଣି ପଢ଼ନ୍ତୁ"

    const val Meaning = "ଅର୍ଥ"
    const val ShowMeaning = "ଅର୍ଥ ଦେଖାନ୍ତୁ"
    const val HideMeaning = "ଅର୍ଥ ଲୁଚାନ୍ତୁ"

    const val IntroDefault = "ପ୍ରାରମ୍ଭିକ ପାଠ"
    const val SectionStotram = "॥ ଶିଵ ପଞ୍ଚାକ୍ଷର ସ୍ତୋତ୍ରମ୍ ॥"
    const val SectionPhalashruti = "॥ ଫଳଶ୍ରୁତି ॥"

    const val JaapTitle = "ଆପଣଙ୍କ ପାଠ"
    const val JaapNever = "ଆପଣ ଏପର୍ଯ୍ୟନ୍ତ ଥରେ ବି ପାଠ କରି ନାହାନ୍ତି। ଆରମ୍ଭ କରନ୍ତୁ।"

    const val ResetCount = "ଗଣନା ଶୂନ୍ୟ କରନ୍ତୁ"
    const val OfflineNote =
        "ଏହି ପାଠ ଓ ଗୀତ ଆପଣଙ୍କ ଫୋନରେ ସଞ୍ଚିତ ଅଛି। ପାଠ କରିବା ପାଇଁ ଇଣ୍ଟରନେଟ୍ ଦରକାର ନାହିଁ।"
    const val SourceNote = "ପାଠ: ଶିଵ ପଞ୍ଚାକ୍ଷର ସ୍ତୋତ୍ରମ୍, ଆଦି ଶଙ୍କରାଚାର୍ଯ୍ୟ"

    const val Back = "ଫେରନ୍ତୁ"
    const val Loading = "ପାଠ ଖୋଲୁଛି…"
    const val LoadError = "ପାଠ ଖୋଲିପାରିଲା ନାହିଁ।"
    const val Retry = "ପୁଣି ଚେଷ୍ଟା କରନ୍ତୁ"

    const val Complete = "ପାଠ ସମ୍ପୂର୍ଣ୍ଣ ହେଲା"
    const val Completed = "ଆପଣଙ୍କ ପାଠ ଗଣନାରେ ଯୋଡ଼ାଗଲା। ଓଁ ନମଃ ଶିଵାୟ।"

    const val FontBigger = "ଅ+"
    const val FontSmaller = "ଅ−"

    // audio
    const val Play = "ଶୁଣନ୍ତୁ"
    const val Pause = "ବିରାମ"
    const val Singer = "ସ୍ୱାମୀ ଓମ୍କାରାନନ୍ଦ"

    // sync marking
    const val AlignStart = "ସ୍ୱର ମେଳାଉଣି"
    const val AlignBegin = "ମେଳାଉଣି ଆରମ୍ଭ କରନ୍ତୁ"
    const val AlignTitle = "ସ୍ୱର ସହିତ ମେଳାଉଣି କରନ୍ତୁ"
    fun alignProgress(done: Int, total: Int) = done.inOdia() + " / " + total.inOdia() + " ଚିହ୍ନିତ"
    const val MarkNow = "ଏବେ"
    const val AlignStop = "ମେଳାଉଣି ସରିଲା"
    const val AlignHint =
        "ଗୀତ ବାଜୁଥିବା ବେଳେ ପ୍ରତ୍ୟେକ ଶ୍ଳୋକ ଆରମ୍ଭ ହେଲା ମାତ୍ରେ ସେହି ଶ୍ଳୋକକୁ ଦବାନ୍ତୁ। " +
        "ଏହା ଥରେ କଲେ ପରେ ସ୍ୱର ସହିତ ପାଠ ମିଳିଯିବ।"
    const val AlignDone = "ମେଳାଉଣି ସଞ୍ଚିତ ହେଲା"
    const val NoMark = "ଏହି ଶ୍ଳୋକର ସ୍ଥାନ ଏପର୍ଯ୍ୟନ୍ତ ଚିହ୍ନିତ ହୋଇନାହିଁ।"
    const val Marked = "ଚିହ୍ନିତ"
    const val ClearMarks = "ମେଳାଉଣି ଲିଭାନ୍ତୁ"
    const val TapToMark = "ଏବେ ଦବାନ୍ତୁ"
    const val SyncedNote = "ସ୍ୱର ସହିତ ମେଳ ହୋଇଛି"
    const val NotSyncedNote = "ସ୍ୱର ସହିତ ମେଳାଉଣି ହୋଇନାହିଁ"
}
