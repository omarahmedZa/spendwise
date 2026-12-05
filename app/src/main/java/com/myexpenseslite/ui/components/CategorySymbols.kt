package com.myexpenseslite.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

data class CategorySymbol(val key: String, val label: String, val group: String)

/**
 * Material Symbols bundled with material-icons-core and material-icons-extended. Names are
 * stored as category icon keys; ImageVectors are built lazily by [iconFor] as tiles become
 * visible.
 */
object CategorySymbols {
    val all: List<CategorySymbol> = listOf(
        CategorySymbol("Abc", "Abc", "Other"),
        CategorySymbol("AcUnit", "Ac Unit", "Other"),
        CategorySymbol("AccessAlarm", "Access Alarm", "Other"),
        CategorySymbol("AccessAlarms", "Access Alarms", "Other"),
        CategorySymbol("AccessTime", "Access Time", "Other"),
        CategorySymbol("AccessTimeFilled", "Access Time Filled", "Other"),
        CategorySymbol("Accessibility", "Accessibility", "People"),
        CategorySymbol("AccessibilityNew", "Accessibility New", "People"),
        CategorySymbol("Accessible", "Accessible", "Other"),
        CategorySymbol("AccessibleForward", "Accessible Forward", "Other"),
        CategorySymbol("AccountBalance", "Account Balance", "Common"),
        CategorySymbol("AccountBalanceWallet", "Account Balance Wallet", "Finance"),
        CategorySymbol("AccountBox", "Account Box", "Finance"),
        CategorySymbol("AccountCircle", "Account Circle", "Common"),
        CategorySymbol("AccountTree", "Account Tree", "Finance"),
        CategorySymbol("AdUnits", "Ad Units", "Other"),
        CategorySymbol("Adb", "Adb", "Other"),
        CategorySymbol("Add", "Add", "Common"),
        CategorySymbol("AddAPhoto", "Add A Photo", "Media & Art"),
        CategorySymbol("AddAlarm", "Add Alarm", "Symbols"),
        CategorySymbol("AddAlert", "Add Alert", "Symbols"),
        CategorySymbol("AddBox", "Add Box", "Symbols"),
        CategorySymbol("AddBusiness", "Add Business", "Work & Devices"),
        CategorySymbol("AddCard", "Add Card", "Finance"),
        CategorySymbol("AddChart", "Add Chart", "Finance"),
        CategorySymbol("AddCircle", "Add Circle", "Symbols"),
        CategorySymbol("AddCircleOutline", "Add Circle Outline", "Symbols"),
        CategorySymbol("AddComment", "Add Comment", "Communication"),
        CategorySymbol("AddHome", "Add Home", "Home"),
        CategorySymbol("AddHomeWork", "Add Home Work", "Home"),
        CategorySymbol("AddIcCall", "Add Ic Call", "Communication"),
        CategorySymbol("AddLink", "Add Link", "Symbols"),
        CategorySymbol("AddLocation", "Add Location", "Symbols"),
        CategorySymbol("AddLocationAlt", "Add Location Alt", "Symbols"),
        CategorySymbol("AddModerator", "Add Moderator", "Symbols"),
        CategorySymbol("AddPhotoAlternate", "Add Photo Alternate", "Communication"),
        CategorySymbol("AddReaction", "Add Reaction", "Symbols"),
        CategorySymbol("AddRoad", "Add Road", "Symbols"),
        CategorySymbol("AddShoppingCart", "Add Shopping Cart", "Shopping"),
        CategorySymbol("AddTask", "Add Task", "Symbols"),
        CategorySymbol("AddToDrive", "Add To Drive", "Symbols"),
        CategorySymbol("AddToHomeScreen", "Add To Home Screen", "Home"),
        CategorySymbol("AddToPhotos", "Add To Photos", "Symbols"),
        CategorySymbol("AddToQueue", "Add To Queue", "Symbols"),
        CategorySymbol("Addchart", "Addchart", "Other"),
        CategorySymbol("AdfScanner", "Adf Scanner", "Other"),
        CategorySymbol("Adjust", "Adjust", "Other"),
        CategorySymbol("AdminPanelSettings", "Admin Panel Settings", "Security"),
        CategorySymbol("AdsClick", "Ads Click", "Other"),
        CategorySymbol("Agriculture", "Agriculture", "Work & Devices"),
        CategorySymbol("Air", "Air", "Nature & Weather"),
        CategorySymbol("AirlineSeatFlat", "Airline Seat Flat", "Other"),
        CategorySymbol("AirlineSeatFlatAngled", "Airline Seat Flat Angled", "Other"),
        CategorySymbol("AirlineSeatIndividualSuite", "Airline Seat Individual Suite", "Other"),
        CategorySymbol("AirlineSeatLegroomExtra", "Airline Seat Legroom Extra", "Other"),
        CategorySymbol("AirlineSeatLegroomNormal", "Airline Seat Legroom Normal", "Other"),
        CategorySymbol("AirlineSeatLegroomReduced", "Airline Seat Legroom Reduced", "Other"),
        CategorySymbol("AirlineSeatReclineExtra", "Airline Seat Recline Extra", "Other"),
        CategorySymbol("AirlineSeatReclineNormal", "Airline Seat Recline Normal", "Other"),
        CategorySymbol("AirlineStops", "Airline Stops", "Other"),
        CategorySymbol("Airlines", "Airlines", "Other"),
        CategorySymbol("AirplaneTicket", "Airplane Ticket", "Other"),
        CategorySymbol("AirplanemodeActive", "Airplanemode Active", "Other"),
        CategorySymbol("AirplanemodeInactive", "Airplanemode Inactive", "Other"),
        CategorySymbol("Airplay", "Airplay", "Other"),
        CategorySymbol("AirportShuttle", "Airport Shuttle", "Transport"),
        CategorySymbol("Alarm", "Alarm", "Other"),
        CategorySymbol("AlarmAdd", "Alarm Add", "Symbols"),
        CategorySymbol("AlarmOff", "Alarm Off", "Other"),
        CategorySymbol("AlarmOn", "Alarm On", "Other"),
        CategorySymbol("Album", "Album", "Media & Art"),
        CategorySymbol("AlignHorizontalCenter", "Align Horizontal Center", "Other"),
        CategorySymbol("AlignHorizontalLeft", "Align Horizontal Left", "Other"),
        CategorySymbol("AlignHorizontalRight", "Align Horizontal Right", "Other"),
        CategorySymbol("AlignVerticalBottom", "Align Vertical Bottom", "Other"),
        CategorySymbol("AlignVerticalCenter", "Align Vertical Center", "Other"),
        CategorySymbol("AlignVerticalTop", "Align Vertical Top", "Other"),
        CategorySymbol("AllInbox", "All Inbox", "Communication"),
        CategorySymbol("AllInclusive", "All Inclusive", "Other"),
        CategorySymbol("AllOut", "All Out", "Other"),
        CategorySymbol("AltRoute", "Alt Route", "Other"),
        CategorySymbol("AlternateEmail", "Alternate Email", "Communication"),
        CategorySymbol("AmpStories", "Amp Stories", "Other"),
        CategorySymbol("Analytics", "Analytics", "Finance"),
        CategorySymbol("Anchor", "Anchor", "Other"),
        CategorySymbol("Android", "Android", "Other"),
        CategorySymbol("Animation", "Animation", "Media & Art"),
        CategorySymbol("Announcement", "Announcement", "Other"),
        CategorySymbol("Aod", "Aod", "Other"),
        CategorySymbol("Apartment", "Apartment", "Home"),
        CategorySymbol("Api", "Api", "Other"),
        CategorySymbol("AppBlocking", "App Blocking", "Other"),
        CategorySymbol("AppRegistration", "App Registration", "Other"),
        CategorySymbol("AppSettingsAlt", "App Settings Alt", "Tools"),
        CategorySymbol("AppShortcut", "App Shortcut", "Other"),
        CategorySymbol("Approval", "Approval", "Other"),
        CategorySymbol("Apps", "Apps", "Other"),
        CategorySymbol("AppsOutage", "Apps Outage", "Other"),
        CategorySymbol("Architecture", "Architecture", "Work & Devices"),
        CategorySymbol("Archive", "Archive", "Other"),
        CategorySymbol("AreaChart", "Area Chart", "Finance"),
        CategorySymbol("ArrowBack", "Arrow Back", "Common"),
        CategorySymbol("ArrowBackIos", "Arrow Back Ios", "Symbols"),
        CategorySymbol("ArrowBackIosNew", "Arrow Back Ios New", "Symbols"),
        CategorySymbol("ArrowCircleDown", "Arrow Circle Down", "Symbols"),
        CategorySymbol("ArrowCircleLeft", "Arrow Circle Left", "Symbols"),
        CategorySymbol("ArrowCircleRight", "Arrow Circle Right", "Symbols"),
        CategorySymbol("ArrowCircleUp", "Arrow Circle Up", "Symbols"),
        CategorySymbol("ArrowDownward", "Arrow Downward", "Symbols"),
        CategorySymbol("ArrowDropDown", "Arrow Drop Down", "Nature & Weather"),
        CategorySymbol("ArrowDropDownCircle", "Arrow Drop Down Circle", "Nature & Weather"),
        CategorySymbol("ArrowDropUp", "Arrow Drop Up", "Nature & Weather"),
        CategorySymbol("ArrowForward", "Arrow Forward", "Common"),
        CategorySymbol("ArrowForwardIos", "Arrow Forward Ios", "Symbols"),
        CategorySymbol("ArrowLeft", "Arrow Left", "Symbols"),
        CategorySymbol("ArrowOutward", "Arrow Outward", "Symbols"),
        CategorySymbol("ArrowRight", "Arrow Right", "Symbols"),
        CategorySymbol("ArrowRightAlt", "Arrow Right Alt", "Symbols"),
        CategorySymbol("ArrowUpward", "Arrow Upward", "Symbols"),
        CategorySymbol("ArtTrack", "Art Track", "Media & Art"),
        CategorySymbol("Article", "Article", "Other"),
        CategorySymbol("AspectRatio", "Aspect Ratio", "Other"),
        CategorySymbol("Assessment", "Assessment", "Other"),
        CategorySymbol("Assignment", "Assignment", "Work & Devices"),
        CategorySymbol("AssignmentInd", "Assignment Ind", "Work & Devices"),
        CategorySymbol("AssignmentLate", "Assignment Late", "Work & Devices"),
        CategorySymbol("AssignmentReturn", "Assignment Return", "Work & Devices"),
        CategorySymbol("AssignmentReturned", "Assignment Returned", "Work & Devices"),
        CategorySymbol("AssignmentTurnedIn", "Assignment Turned In", "Work & Devices"),
        CategorySymbol("AssistWalker", "Assist Walker", "Other"),
        CategorySymbol("Assistant", "Assistant", "Other"),
        CategorySymbol("AssistantDirection", "Assistant Direction", "Other"),
        CategorySymbol("AssistantPhoto", "Assistant Photo", "Media & Art"),
        CategorySymbol("AssuredWorkload", "Assured Workload", "Other"),
        CategorySymbol("Atm", "Atm", "Finance"),
        CategorySymbol("AttachEmail", "Attach Email", "Finance"),
        CategorySymbol("AttachFile", "Attach File", "Finance"),
        CategorySymbol("AttachMoney", "Attach Money", "Finance"),
        CategorySymbol("Attachment", "Attachment", "Other"),
        CategorySymbol("Attractions", "Attractions", "Other"),
        CategorySymbol("Attribution", "Attribution", "Other"),
        CategorySymbol("AudioFile", "Audio File", "Other"),
        CategorySymbol("Audiotrack", "Audiotrack", "Media & Art"),
        CategorySymbol("AutoAwesome", "Auto Awesome", "Tools"),
        CategorySymbol("AutoAwesomeMosaic", "Auto Awesome Mosaic", "Tools"),
        CategorySymbol("AutoAwesomeMotion", "Auto Awesome Motion", "Tools"),
        CategorySymbol("AutoDelete", "Auto Delete", "Tools"),
        CategorySymbol("AutoFixHigh", "Auto Fix High", "Tools"),
        CategorySymbol("AutoFixNormal", "Auto Fix Normal", "Tools"),
        CategorySymbol("AutoFixOff", "Auto Fix Off", "Tools"),
        CategorySymbol("AutoGraph", "Auto Graph", "Tools"),
        CategorySymbol("AutoMode", "Auto Mode", "Tools"),
        CategorySymbol("AutoStories", "Auto Stories", "Tools"),
        CategorySymbol("AutofpsSelect", "Autofps Select", "Other"),
        CategorySymbol("Autorenew", "Autorenew", "Other"),
        CategorySymbol("AvTimer", "Av Timer", "Other"),
        CategorySymbol("BabyChangingStation", "Baby Changing Station", "Transport"),
        CategorySymbol("BackHand", "Back Hand", "Other"),
        CategorySymbol("Backpack", "Backpack", "Other"),
        CategorySymbol("Backspace", "Backspace", "Other"),
        CategorySymbol("Backup", "Backup", "Other"),
        CategorySymbol("BackupTable", "Backup Table", "Other"),
        CategorySymbol("Badge", "Badge", "Security"),
        CategorySymbol("BakeryDining", "Bakery Dining", "Food & Drink"),
        CategorySymbol("Balance", "Balance", "Finance"),
        CategorySymbol("Balcony", "Balcony", "Other"),
        CategorySymbol("Ballot", "Ballot", "Other"),
        CategorySymbol("BarChart", "Bar Chart", "Food & Drink"),
        CategorySymbol("BatchPrediction", "Batch Prediction", "Other"),
        CategorySymbol("Bathroom", "Bathroom", "Other"),
        CategorySymbol("Bathtub", "Bathtub", "Home"),
        CategorySymbol("Battery0Bar", "Battery0 Bar", "Food & Drink"),
        CategorySymbol("Battery1Bar", "Battery1 Bar", "Food & Drink"),
        CategorySymbol("Battery2Bar", "Battery2 Bar", "Food & Drink"),
        CategorySymbol("Battery3Bar", "Battery3 Bar", "Food & Drink"),
        CategorySymbol("Battery4Bar", "Battery4 Bar", "Food & Drink"),
        CategorySymbol("Battery5Bar", "Battery5 Bar", "Food & Drink"),
        CategorySymbol("Battery6Bar", "Battery6 Bar", "Food & Drink"),
        CategorySymbol("BatteryAlert", "Battery Alert", "Other"),
        CategorySymbol("BatteryChargingFull", "Battery Charging Full", "Other"),
        CategorySymbol("BatteryFull", "Battery Full", "Other"),
        CategorySymbol("BatterySaver", "Battery Saver", "Other"),
        CategorySymbol("BatteryStd", "Battery Std", "Other"),
        CategorySymbol("BatteryUnknown", "Battery Unknown", "Other"),
        CategorySymbol("BeachAccess", "Beach Access", "Leisure"),
        CategorySymbol("Bed", "Bed", "Home"),
        CategorySymbol("BedroomBaby", "Bedroom Baby", "People"),
        CategorySymbol("BedroomChild", "Bedroom Child", "People"),
        CategorySymbol("BedroomParent", "Bedroom Parent", "Other"),
        CategorySymbol("Bedtime", "Bedtime", "Other"),
        CategorySymbol("BedtimeOff", "Bedtime Off", "Other"),
        CategorySymbol("Beenhere", "Beenhere", "Other"),
        CategorySymbol("Bento", "Bento", "Other"),
        CategorySymbol("BikeScooter", "Bike Scooter", "Transport"),
        CategorySymbol("Biotech", "Biotech", "Work & Devices"),
        CategorySymbol("Blender", "Blender", "Home"),
        CategorySymbol("Blind", "Blind", "Other"),
        CategorySymbol("Blinds", "Blinds", "Other"),
        CategorySymbol("BlindsClosed", "Blinds Closed", "Other"),
        CategorySymbol("Block", "Block", "Other"),
        CategorySymbol("Bloodtype", "Bloodtype", "Other"),
        CategorySymbol("Bluetooth", "Bluetooth", "Other"),
        CategorySymbol("BluetoothAudio", "Bluetooth Audio", "Other"),
        CategorySymbol("BluetoothConnected", "Bluetooth Connected", "Other"),
        CategorySymbol("BluetoothDisabled", "Bluetooth Disabled", "Other"),
        CategorySymbol("BluetoothDrive", "Bluetooth Drive", "Other"),
        CategorySymbol("BluetoothSearching", "Bluetooth Searching", "Other"),
        CategorySymbol("BlurCircular", "Blur Circular", "Other"),
        CategorySymbol("BlurLinear", "Blur Linear", "Other"),
        CategorySymbol("BlurOff", "Blur Off", "Other"),
        CategorySymbol("BlurOn", "Blur On", "Other"),
        CategorySymbol("Bolt", "Bolt", "Common"),
        CategorySymbol("Book", "Book", "Leisure"),
        CategorySymbol("BookOnline", "Book Online", "Leisure"),
        CategorySymbol("Bookmark", "Bookmark", "Other"),
        CategorySymbol("BookmarkAdd", "Bookmark Add", "Symbols"),
        CategorySymbol("BookmarkAdded", "Bookmark Added", "Other"),
        CategorySymbol("BookmarkBorder", "Bookmark Border", "Other"),
        CategorySymbol("BookmarkRemove", "Bookmark Remove", "Symbols"),
        CategorySymbol("Bookmarks", "Bookmarks", "Other"),
        CategorySymbol("BorderAll", "Border All", "Other"),
        CategorySymbol("BorderBottom", "Border Bottom", "Other"),
        CategorySymbol("BorderClear", "Border Clear", "Other"),
        CategorySymbol("BorderColor", "Border Color", "Media & Art"),
        CategorySymbol("BorderHorizontal", "Border Horizontal", "Other"),
        CategorySymbol("BorderInner", "Border Inner", "Other"),
        CategorySymbol("BorderLeft", "Border Left", "Other"),
        CategorySymbol("BorderOuter", "Border Outer", "Other"),
        CategorySymbol("BorderRight", "Border Right", "Other"),
        CategorySymbol("BorderStyle", "Border Style", "Other"),
        CategorySymbol("BorderTop", "Border Top", "Other"),
        CategorySymbol("BorderVertical", "Border Vertical", "Other"),
        CategorySymbol("Boy", "Boy", "People"),
        CategorySymbol("BrandingWatermark", "Branding Watermark", "Other"),
        CategorySymbol("BreakfastDining", "Breakfast Dining", "Food & Drink"),
        CategorySymbol("Brightness1", "Brightness1", "Other"),
        CategorySymbol("Brightness2", "Brightness2", "Other"),
        CategorySymbol("Brightness3", "Brightness3", "Other"),
        CategorySymbol("Brightness4", "Brightness4", "Other"),
        CategorySymbol("Brightness5", "Brightness5", "Other"),
        CategorySymbol("Brightness6", "Brightness6", "Other"),
        CategorySymbol("Brightness7", "Brightness7", "Other"),
        CategorySymbol("BrightnessAuto", "Brightness Auto", "Tools"),
        CategorySymbol("BrightnessHigh", "Brightness High", "Other"),
        CategorySymbol("BrightnessLow", "Brightness Low", "Other"),
        CategorySymbol("BrightnessMedium", "Brightness Medium", "Other"),
        CategorySymbol("BroadcastOnHome", "Broadcast On Home", "Home"),
        CategorySymbol("BroadcastOnPersonal", "Broadcast On Personal", "Other"),
        CategorySymbol("BrokenImage", "Broken Image", "Other"),
        CategorySymbol("BrowseGallery", "Browse Gallery", "Other"),
        CategorySymbol("BrowserNotSupported", "Browser Not Supported", "Other"),
        CategorySymbol("BrowserUpdated", "Browser Updated", "Other"),
        CategorySymbol("BrunchDining", "Brunch Dining", "Food & Drink"),
        CategorySymbol("Brush", "Brush", "Media & Art"),
        CategorySymbol("BubbleChart", "Bubble Chart", "Finance"),
        CategorySymbol("BugReport", "Bug Report", "Nature & Weather"),
        CategorySymbol("Build", "Build", "Common"),
        CategorySymbol("BuildCircle", "Build Circle", "Tools"),
        CategorySymbol("Bungalow", "Bungalow", "Other"),
        CategorySymbol("BurstMode", "Burst Mode", "Other"),
        CategorySymbol("BusAlert", "Bus Alert", "Transport"),
        CategorySymbol("Business", "Business", "Work & Devices"),
        CategorySymbol("BusinessCenter", "Business Center", "Work & Devices"),
        CategorySymbol("Cabin", "Cabin", "Other"),
        CategorySymbol("Cable", "Cable", "Other"),
        CategorySymbol("Cached", "Cached", "Other"),
        CategorySymbol("Cake", "Cake", "Food & Drink"),
        CategorySymbol("Calculate", "Calculate", "Finance"),
        CategorySymbol("CalendarMonth", "Calendar Month", "Other"),
        CategorySymbol("CalendarToday", "Calendar Today", "Other"),
        CategorySymbol("CalendarViewDay", "Calendar View Day", "Other"),
        CategorySymbol("CalendarViewMonth", "Calendar View Month", "Other"),
        CategorySymbol("CalendarViewWeek", "Calendar View Week", "Other"),
        CategorySymbol("Call", "Call", "Communication"),
        CategorySymbol("CallEnd", "Call End", "Communication"),
        CategorySymbol("CallMade", "Call Made", "Communication"),
        CategorySymbol("CallMerge", "Call Merge", "Communication"),
        CategorySymbol("CallMissed", "Call Missed", "Communication"),
        CategorySymbol("CallMissedOutgoing", "Call Missed Outgoing", "Communication"),
        CategorySymbol("CallReceived", "Call Received", "Communication"),
        CategorySymbol("CallSplit", "Call Split", "Communication"),
        CategorySymbol("CallToAction", "Call To Action", "Communication"),
        CategorySymbol("Camera", "Camera", "Work & Devices"),
        CategorySymbol("CameraAlt", "Camera Alt", "Work & Devices"),
        CategorySymbol("CameraEnhance", "Camera Enhance", "Work & Devices"),
        CategorySymbol("CameraFront", "Camera Front", "Work & Devices"),
        CategorySymbol("CameraIndoor", "Camera Indoor", "Work & Devices"),
        CategorySymbol("CameraOutdoor", "Camera Outdoor", "Work & Devices"),
        CategorySymbol("CameraRear", "Camera Rear", "Work & Devices"),
        CategorySymbol("CameraRoll", "Camera Roll", "Work & Devices"),
        CategorySymbol("Cameraswitch", "Cameraswitch", "Other"),
        CategorySymbol("Campaign", "Campaign", "Other"),
        CategorySymbol("Cancel", "Cancel", "Other"),
        CategorySymbol("CancelPresentation", "Cancel Presentation", "Work & Devices"),
        CategorySymbol("CancelScheduleSend", "Cancel Schedule Send", "Communication"),
        CategorySymbol("CandlestickChart", "Candlestick Chart", "Finance"),
        CategorySymbol("CarCrash", "Car Crash", "Transport"),
        CategorySymbol("CarRental", "Car Rental", "Transport"),
        CategorySymbol("CarRepair", "Car Repair", "Transport"),
        CategorySymbol("CardGiftcard", "Card Giftcard", "Common"),
        CategorySymbol("CardMembership", "Card Membership", "Finance"),
        CategorySymbol("CardTravel", "Card Travel", "Finance"),
        CategorySymbol("Carpenter", "Carpenter", "Tools"),
        CategorySymbol("Cases", "Cases", "Other"),
        CategorySymbol("Casino", "Casino", "Other"),
        CategorySymbol("Cast", "Cast", "Other"),
        CategorySymbol("CastConnected", "Cast Connected", "Other"),
        CategorySymbol("CastForEducation", "Cast For Education", "Other"),
        CategorySymbol("Castle", "Castle", "Other"),
        CategorySymbol("CatchingPokemon", "Catching Pokemon", "Other"),
        CategorySymbol("Category", "Category", "Common"),
        CategorySymbol("Celebration", "Celebration", "Leisure"),
        CategorySymbol("CellTower", "Cell Tower", "Other"),
        CategorySymbol("CellWifi", "Cell Wifi", "Communication"),
        CategorySymbol("CenterFocusStrong", "Center Focus Strong", "Other"),
        CategorySymbol("CenterFocusWeak", "Center Focus Weak", "Other"),
        CategorySymbol("Chair", "Chair", "Home"),
        CategorySymbol("ChairAlt", "Chair Alt", "Home"),
        CategorySymbol("Chalet", "Chalet", "Other"),
        CategorySymbol("ChangeCircle", "Change Circle", "Symbols"),
        CategorySymbol("ChangeHistory", "Change History", "Other"),
        CategorySymbol("ChargingStation", "Charging Station", "Transport"),
        CategorySymbol("Chat", "Chat", "Communication"),
        CategorySymbol("ChatBubble", "Chat Bubble", "Communication"),
        CategorySymbol("ChatBubbleOutline", "Chat Bubble Outline", "Communication"),
        CategorySymbol("Check", "Check", "Common"),
        CategorySymbol("CheckBox", "Check Box", "Symbols"),
        CategorySymbol("CheckBoxOutlineBlank", "Check Box Outline Blank", "Symbols"),
        CategorySymbol("CheckCircle", "Check Circle", "Symbols"),
        CategorySymbol("CheckCircleOutline", "Check Circle Outline", "Symbols"),
        CategorySymbol("Checklist", "Checklist", "Other"),
        CategorySymbol("ChecklistRtl", "Checklist Rtl", "Other"),
        CategorySymbol("Checkroom", "Checkroom", "Other"),
        CategorySymbol("ChevronLeft", "Chevron Left", "Symbols"),
        CategorySymbol("ChevronRight", "Chevron Right", "Symbols"),
        CategorySymbol("ChildCare", "Child Care", "People"),
        CategorySymbol("ChildFriendly", "Child Friendly", "People"),
        CategorySymbol("ChromeReaderMode", "Chrome Reader Mode", "Other"),
        CategorySymbol("Church", "Church", "Other"),
        CategorySymbol("Circle", "Circle", "Symbols"),
        CategorySymbol("CircleNotifications", "Circle Notifications", "Symbols"),
        CategorySymbol("Class", "Class", "Other"),
        CategorySymbol("CleanHands", "Clean Hands", "Home"),
        CategorySymbol("CleaningServices", "Cleaning Services", "Common"),
        CategorySymbol("Clear", "Clear", "Other"),
        CategorySymbol("ClearAll", "Clear All", "Other"),
        CategorySymbol("Close", "Close", "Common"),
        CategorySymbol("CloseFullscreen", "Close Fullscreen", "Symbols"),
        CategorySymbol("ClosedCaption", "Closed Caption", "Other"),
        CategorySymbol("ClosedCaptionDisabled", "Closed Caption Disabled", "Other"),
        CategorySymbol("ClosedCaptionOff", "Closed Caption Off", "Other"),
        CategorySymbol("Cloud", "Cloud", "Nature & Weather"),
        CategorySymbol("CloudCircle", "Cloud Circle", "Nature & Weather"),
        CategorySymbol("CloudDone", "Cloud Done", "Nature & Weather"),
        CategorySymbol("CloudDownload", "Cloud Download", "Nature & Weather"),
        CategorySymbol("CloudOff", "Cloud Off", "Nature & Weather"),
        CategorySymbol("CloudQueue", "Cloud Queue", "Nature & Weather"),
        CategorySymbol("CloudSync", "Cloud Sync", "Nature & Weather"),
        CategorySymbol("CloudUpload", "Cloud Upload", "Nature & Weather"),
        CategorySymbol("Co2", "Co2", "Other"),
        CategorySymbol("CoPresent", "Co Present", "Other"),
        CategorySymbol("Code", "Code", "Work & Devices"),
        CategorySymbol("CodeOff", "Code Off", "Work & Devices"),
        CategorySymbol("Coffee", "Coffee", "Food & Drink"),
        CategorySymbol("CoffeeMaker", "Coffee Maker", "Food & Drink"),
        CategorySymbol("Collections", "Collections", "Other"),
        CategorySymbol("CollectionsBookmark", "Collections Bookmark", "Other"),
        CategorySymbol("ColorLens", "Color Lens", "Media & Art"),
        CategorySymbol("Colorize", "Colorize", "Other"),
        CategorySymbol("Comment", "Comment", "Communication"),
        CategorySymbol("CommentBank", "Comment Bank", "Finance"),
        CategorySymbol("CommentsDisabled", "Comments Disabled", "Other"),
        CategorySymbol("Commit", "Commit", "Other"),
        CategorySymbol("Commute", "Commute", "Transport"),
        CategorySymbol("Compare", "Compare", "Other"),
        CategorySymbol("CompareArrows", "Compare Arrows", "Other"),
        CategorySymbol("CompassCalibration", "Compass Calibration", "Travel"),
        CategorySymbol("Compost", "Compost", "Other"),
        CategorySymbol("Compress", "Compress", "Other"),
        CategorySymbol("Computer", "Computer", "Work & Devices"),
        CategorySymbol("ConfirmationNumber", "Confirmation Number", "Other"),
        CategorySymbol("ConnectWithoutContact", "Connect Without Contact", "Communication"),
        CategorySymbol("ConnectedTv", "Connected Tv", "Media & Art"),
        CategorySymbol("ConnectingAirports", "Connecting Airports", "Other"),
        CategorySymbol("Construction", "Construction", "Work & Devices"),
        CategorySymbol("ContactEmergency", "Contact Emergency", "Communication"),
        CategorySymbol("ContactMail", "Contact Mail", "Communication"),
        CategorySymbol("ContactPage", "Contact Page", "Communication"),
        CategorySymbol("ContactPhone", "Contact Phone", "Work & Devices"),
        CategorySymbol("ContactSupport", "Contact Support", "People"),
        CategorySymbol("Contactless", "Contactless", "Other"),
        CategorySymbol("Contacts", "Contacts", "Other"),
        CategorySymbol("ContentCopy", "Content Copy", "Other"),
        CategorySymbol("ContentCut", "Content Cut", "Other"),
        CategorySymbol("ContentPaste", "Content Paste", "Other"),
        CategorySymbol("ContentPasteGo", "Content Paste Go", "Other"),
        CategorySymbol("ContentPasteOff", "Content Paste Off", "Other"),
        CategorySymbol("ContentPasteSearch", "Content Paste Search", "Symbols"),
        CategorySymbol("Contrast", "Contrast", "Other"),
        CategorySymbol("ControlCamera", "Control Camera", "Work & Devices"),
        CategorySymbol("ControlPoint", "Control Point", "Other"),
        CategorySymbol("ControlPointDuplicate", "Control Point Duplicate", "Other"),
        CategorySymbol("Cookie", "Cookie", "Food & Drink"),
        CategorySymbol("CopyAll", "Copy All", "Other"),
        CategorySymbol("Copyright", "Copyright", "Other"),
        CategorySymbol("Coronavirus", "Coronavirus", "Health"),
        CategorySymbol("CorporateFare", "Corporate Fare", "Other"),
        CategorySymbol("Cottage", "Cottage", "Other"),
        CategorySymbol("Countertops", "Countertops", "Home"),
        CategorySymbol("Create", "Create", "Other"),
        CategorySymbol("CreateNewFolder", "Create New Folder", "Other"),
        CategorySymbol("CreditCard", "Credit Card", "Finance"),
        CategorySymbol("CreditCardOff", "Credit Card Off", "Finance"),
        CategorySymbol("CreditScore", "Credit Score", "Finance"),
        CategorySymbol("Crib", "Crib", "Other"),
        CategorySymbol("CrisisAlert", "Crisis Alert", "Other"),
        CategorySymbol("Crop", "Crop", "Tools"),
        CategorySymbol("Crop169", "Crop169", "Other"),
        CategorySymbol("Crop32", "Crop32", "Other"),
        CategorySymbol("Crop54", "Crop54", "Other"),
        CategorySymbol("Crop75", "Crop75", "Other"),
        CategorySymbol("CropDin", "Crop Din", "Tools"),
        CategorySymbol("CropFree", "Crop Free", "Tools"),
        CategorySymbol("CropLandscape", "Crop Landscape", "Nature & Weather"),
        CategorySymbol("CropOriginal", "Crop Original", "Tools"),
        CategorySymbol("CropPortrait", "Crop Portrait", "Tools"),
        CategorySymbol("CropRotate", "Crop Rotate", "Tools"),
        CategorySymbol("CropSquare", "Crop Square", "Tools"),
        CategorySymbol("CrueltyFree", "Cruelty Free", "Nature & Weather"),
        CategorySymbol("Css", "Css", "Other"),
        CategorySymbol("CurrencyBitcoin", "Currency Bitcoin", "Finance"),
        CategorySymbol("CurrencyExchange", "Currency Exchange", "Finance"),
        CategorySymbol("CurrencyFranc", "Currency Franc", "Finance"),
        CategorySymbol("CurrencyLira", "Currency Lira", "Finance"),
        CategorySymbol("CurrencyPound", "Currency Pound", "Finance"),
        CategorySymbol("CurrencyRuble", "Currency Ruble", "Finance"),
        CategorySymbol("CurrencyRupee", "Currency Rupee", "Finance"),
        CategorySymbol("CurrencyYen", "Currency Yen", "Finance"),
        CategorySymbol("CurrencyYuan", "Currency Yuan", "Finance"),
        CategorySymbol("Curtains", "Curtains", "Home"),
        CategorySymbol("CurtainsClosed", "Curtains Closed", "Home"),
        CategorySymbol("Cyclone", "Cyclone", "Other"),
        CategorySymbol("Dangerous", "Dangerous", "Other"),
        CategorySymbol("DarkMode", "Dark Mode", "Other"),
        CategorySymbol("Dashboard", "Dashboard", "Common"),
        CategorySymbol("DashboardCustomize", "Dashboard Customize", "Other"),
        CategorySymbol("DataArray", "Data Array", "Other"),
        CategorySymbol("DataExploration", "Data Exploration", "Other"),
        CategorySymbol("DataObject", "Data Object", "Other"),
        CategorySymbol("DataSaverOff", "Data Saver Off", "Other"),
        CategorySymbol("DataSaverOn", "Data Saver On", "Other"),
        CategorySymbol("DataThresholding", "Data Thresholding", "Other"),
        CategorySymbol("DataUsage", "Data Usage", "Other"),
        CategorySymbol("Dataset", "Dataset", "Other"),
        CategorySymbol("DatasetLinked", "Dataset Linked", "Other"),
        CategorySymbol("DateRange", "Date Range", "Common"),
        CategorySymbol("Deblur", "Deblur", "Other"),
        CategorySymbol("Deck", "Deck", "Home"),
        CategorySymbol("Dehaze", "Dehaze", "Other"),
        CategorySymbol("Delete", "Delete", "Common"),
        CategorySymbol("DeleteForever", "Delete Forever", "Symbols"),
        CategorySymbol("DeleteOutline", "Delete Outline", "Symbols"),
        CategorySymbol("DeleteSweep", "Delete Sweep", "Symbols"),
        CategorySymbol("DeliveryDining", "Delivery Dining", "Food & Drink"),
        CategorySymbol("DensityLarge", "Density Large", "Other"),
        CategorySymbol("DensityMedium", "Density Medium", "Other"),
        CategorySymbol("DensitySmall", "Density Small", "Other"),
        CategorySymbol("DepartureBoard", "Departure Board", "Other"),
        CategorySymbol("Description", "Description", "Work & Devices"),
        CategorySymbol("Deselect", "Deselect", "Other"),
        CategorySymbol("DesignServices", "Design Services", "Media & Art"),
        CategorySymbol("Desk", "Desk", "Work & Devices"),
        CategorySymbol("DesktopAccessDisabled", "Desktop Access Disabled", "Other"),
        CategorySymbol("DesktopMac", "Desktop Mac", "Other"),
        CategorySymbol("DesktopWindows", "Desktop Windows", "Other"),
        CategorySymbol("Details", "Details", "Other"),
        CategorySymbol("DeveloperBoard", "Developer Board", "Other"),
        CategorySymbol("DeveloperBoardOff", "Developer Board Off", "Other"),
        CategorySymbol("DeveloperMode", "Developer Mode", "Other"),
        CategorySymbol("DeviceHub", "Device Hub", "Other"),
        CategorySymbol("DeviceThermostat", "Device Thermostat", "Other"),
        CategorySymbol("DeviceUnknown", "Device Unknown", "Other"),
        CategorySymbol("Devices", "Devices", "Work & Devices"),
        CategorySymbol("DevicesFold", "Devices Fold", "Work & Devices"),
        CategorySymbol("DevicesOther", "Devices Other", "Work & Devices"),
        CategorySymbol("DialerSip", "Dialer Sip", "Other"),
        CategorySymbol("Dialpad", "Dialpad", "Other"),
        CategorySymbol("Diamond", "Diamond", "Other"),
        CategorySymbol("Difference", "Difference", "Other"),
        CategorySymbol("Dining", "Dining", "Food & Drink"),
        CategorySymbol("DinnerDining", "Dinner Dining", "Food & Drink"),
        CategorySymbol("Directions", "Directions", "Transport"),
        CategorySymbol("DirectionsBike", "Directions Bike", "Transport"),
        CategorySymbol("DirectionsBoat", "Directions Boat", "Transport"),
        CategorySymbol("DirectionsBoatFilled", "Directions Boat Filled", "Transport"),
        CategorySymbol("DirectionsBus", "Directions Bus", "Common"),
        CategorySymbol("DirectionsBusFilled", "Directions Bus Filled", "Transport"),
        CategorySymbol("DirectionsCar", "Directions Car", "Common"),
        CategorySymbol("DirectionsCarFilled", "Directions Car Filled", "Transport"),
        CategorySymbol("DirectionsOff", "Directions Off", "Transport"),
        CategorySymbol("DirectionsRailway", "Directions Railway", "Transport"),
        CategorySymbol("DirectionsRailwayFilled", "Directions Railway Filled", "Transport"),
        CategorySymbol("DirectionsRun", "Directions Run", "Transport"),
        CategorySymbol("DirectionsSubway", "Directions Subway", "Transport"),
        CategorySymbol("DirectionsSubwayFilled", "Directions Subway Filled", "Transport"),
        CategorySymbol("DirectionsTransit", "Directions Transit", "Transport"),
        CategorySymbol("DirectionsTransitFilled", "Directions Transit Filled", "Transport"),
        CategorySymbol("DirectionsWalk", "Directions Walk", "Transport"),
        CategorySymbol("DirtyLens", "Dirty Lens", "Other"),
        CategorySymbol("DisabledByDefault", "Disabled By Default", "Other"),
        CategorySymbol("DisabledVisible", "Disabled Visible", "Other"),
        CategorySymbol("DiscFull", "Disc Full", "Other"),
        CategorySymbol("Discount", "Discount", "Shopping"),
        CategorySymbol("DisplaySettings", "Display Settings", "Tools"),
        CategorySymbol("Diversity1", "Diversity1", "Other"),
        CategorySymbol("Diversity2", "Diversity2", "Other"),
        CategorySymbol("Diversity3", "Diversity3", "Other"),
        CategorySymbol("Dns", "Dns", "Other"),
        CategorySymbol("DoDisturb", "Do Disturb", "Other"),
        CategorySymbol("DoDisturbAlt", "Do Disturb Alt", "Other"),
        CategorySymbol("DoDisturbOff", "Do Disturb Off", "Other"),
        CategorySymbol("DoDisturbOn", "Do Disturb On", "Other"),
        CategorySymbol("DoNotDisturb", "Do Not Disturb", "Other"),
        CategorySymbol("DoNotDisturbAlt", "Do Not Disturb Alt", "Other"),
        CategorySymbol("DoNotDisturbOff", "Do Not Disturb Off", "Other"),
        CategorySymbol("DoNotDisturbOn", "Do Not Disturb On", "Other"),
        CategorySymbol("DoNotDisturbOnTotalSilence", "Do Not Disturb On Total Silence", "Other"),
        CategorySymbol("DoNotStep", "Do Not Step", "Other"),
        CategorySymbol("DoNotTouch", "Do Not Touch", "Other"),
        CategorySymbol("Dock", "Dock", "Other"),
        CategorySymbol("DocumentScanner", "Document Scanner", "Other"),
        CategorySymbol("Domain", "Domain", "Other"),
        CategorySymbol("DomainAdd", "Domain Add", "Symbols"),
        CategorySymbol("DomainDisabled", "Domain Disabled", "Other"),
        CategorySymbol("DomainVerification", "Domain Verification", "Other"),
        CategorySymbol("Done", "Done", "Other"),
        CategorySymbol("DoneAll", "Done All", "Other"),
        CategorySymbol("DoneOutline", "Done Outline", "Other"),
        CategorySymbol("DonutLarge", "Donut Large", "Food & Drink"),
        CategorySymbol("DonutSmall", "Donut Small", "Food & Drink"),
        CategorySymbol("DoorBack", "Door Back", "Home"),
        CategorySymbol("DoorFront", "Door Front", "Home"),
        CategorySymbol("DoorSliding", "Door Sliding", "Home"),
        CategorySymbol("Doorbell", "Doorbell", "Other"),
        CategorySymbol("DoubleArrow", "Double Arrow", "Symbols"),
        CategorySymbol("DownhillSkiing", "Downhill Skiing", "Other"),
        CategorySymbol("Download", "Download", "Common"),
        CategorySymbol("DownloadDone", "Download Done", "Symbols"),
        CategorySymbol("DownloadForOffline", "Download For Offline", "Symbols"),
        CategorySymbol("Downloading", "Downloading", "Other"),
        CategorySymbol("Drafts", "Drafts", "Other"),
        CategorySymbol("DragHandle", "Drag Handle", "Other"),
        CategorySymbol("DragIndicator", "Drag Indicator", "Other"),
        CategorySymbol("Draw", "Draw", "Media & Art"),
        CategorySymbol("DriveEta", "Drive Eta", "Other"),
        CategorySymbol("DriveFileMove", "Drive File Move", "Other"),
        CategorySymbol("DriveFileMoveRtl", "Drive File Move Rtl", "Other"),
        CategorySymbol("DriveFileRenameOutline", "Drive File Rename Outline", "Other"),
        CategorySymbol("DriveFolderUpload", "Drive Folder Upload", "Symbols"),
        CategorySymbol("Dry", "Dry", "Other"),
        CategorySymbol("DryCleaning", "Dry Cleaning", "Tools"),
        CategorySymbol("Duo", "Duo", "Other"),
        CategorySymbol("Dvr", "Dvr", "Other"),
        CategorySymbol("DynamicFeed", "Dynamic Feed", "Other"),
        CategorySymbol("DynamicForm", "Dynamic Form", "Other"),
        CategorySymbol("EMobiledata", "E Mobiledata", "Other"),
        CategorySymbol("Earbuds", "Earbuds", "Other"),
        CategorySymbol("EarbudsBattery", "Earbuds Battery", "Other"),
        CategorySymbol("East", "East", "Other"),
        CategorySymbol("Eco", "Eco", "Nature & Weather"),
        CategorySymbol("EdgesensorHigh", "Edgesensor High", "Other"),
        CategorySymbol("EdgesensorLow", "Edgesensor Low", "Other"),
        CategorySymbol("Edit", "Edit", "Common"),
        CategorySymbol("EditAttributes", "Edit Attributes", "Symbols"),
        CategorySymbol("EditCalendar", "Edit Calendar", "Symbols"),
        CategorySymbol("EditLocation", "Edit Location", "Symbols"),
        CategorySymbol("EditLocationAlt", "Edit Location Alt", "Symbols"),
        CategorySymbol("EditNote", "Edit Note", "Symbols"),
        CategorySymbol("EditNotifications", "Edit Notifications", "Symbols"),
        CategorySymbol("EditOff", "Edit Off", "Symbols"),
        CategorySymbol("EditRoad", "Edit Road", "Symbols"),
        CategorySymbol("Egg", "Egg", "Food & Drink"),
        CategorySymbol("EggAlt", "Egg Alt", "Food & Drink"),
        CategorySymbol("Eject", "Eject", "Other"),
        CategorySymbol("Elderly", "Elderly", "Health"),
        CategorySymbol("ElderlyWoman", "Elderly Woman", "Health"),
        CategorySymbol("ElectricBike", "Electric Bike", "Transport"),
        CategorySymbol("ElectricBolt", "Electric Bolt", "Home"),
        CategorySymbol("ElectricCar", "Electric Car", "Transport"),
        CategorySymbol("ElectricMeter", "Electric Meter", "Other"),
        CategorySymbol("ElectricMoped", "Electric Moped", "Other"),
        CategorySymbol("ElectricRickshaw", "Electric Rickshaw", "Other"),
        CategorySymbol("ElectricScooter", "Electric Scooter", "Transport"),
        CategorySymbol("ElectricalServices", "Electrical Services", "Tools"),
        CategorySymbol("Elevator", "Elevator", "Other"),
        CategorySymbol("Email", "Email", "Common"),
        CategorySymbol("Emergency", "Emergency", "Other"),
        CategorySymbol("EmergencyRecording", "Emergency Recording", "Other"),
        CategorySymbol("EmergencyShare", "Emergency Share", "Symbols"),
        CategorySymbol("EmojiEmotions", "Emoji Emotions", "Other"),
        CategorySymbol("EmojiEvents", "Emoji Events", "Other"),
        CategorySymbol("EmojiFlags", "Emoji Flags", "Other"),
        CategorySymbol("EmojiFoodBeverage", "Emoji Food Beverage", "Food & Drink"),
        CategorySymbol("EmojiNature", "Emoji Nature", "Other"),
        CategorySymbol("EmojiObjects", "Emoji Objects", "Other"),
        CategorySymbol("EmojiPeople", "Emoji People", "People"),
        CategorySymbol("EmojiSymbols", "Emoji Symbols", "Other"),
        CategorySymbol("EmojiTransportation", "Emoji Transportation", "Other"),
        CategorySymbol("EnergySavingsLeaf", "Energy Savings Leaf", "Finance"),
        CategorySymbol("Engineering", "Engineering", "Work & Devices"),
        CategorySymbol("EnhancedEncryption", "Enhanced Encryption", "Other"),
        CategorySymbol("Equalizer", "Equalizer", "Media & Art"),
        CategorySymbol("Error", "Error", "Symbols"),
        CategorySymbol("ErrorOutline", "Error Outline", "Symbols"),
        CategorySymbol("Escalator", "Escalator", "Other"),
        CategorySymbol("EscalatorWarning", "Escalator Warning", "Symbols"),
        CategorySymbol("Euro", "Euro", "Other"),
        CategorySymbol("EuroSymbol", "Euro Symbol", "Other"),
        CategorySymbol("EvStation", "Ev Station", "Transport"),
        CategorySymbol("Event", "Event", "Other"),
        CategorySymbol("EventAvailable", "Event Available", "Other"),
        CategorySymbol("EventBusy", "Event Busy", "Other"),
        CategorySymbol("EventNote", "Event Note", "Other"),
        CategorySymbol("EventRepeat", "Event Repeat", "Other"),
        CategorySymbol("EventSeat", "Event Seat", "Other"),
        CategorySymbol("ExitToApp", "Exit To App", "Other"),
        CategorySymbol("Expand", "Expand", "Symbols"),
        CategorySymbol("ExpandCircleDown", "Expand Circle Down", "Symbols"),
        CategorySymbol("ExpandLess", "Expand Less", "Symbols"),
        CategorySymbol("ExpandMore", "Expand More", "Symbols"),
        CategorySymbol("Explicit", "Explicit", "Other"),
        CategorySymbol("Explore", "Explore", "Travel"),
        CategorySymbol("ExploreOff", "Explore Off", "Travel"),
        CategorySymbol("Exposure", "Exposure", "Other"),
        CategorySymbol("ExposureNeg1", "Exposure Neg1", "Other"),
        CategorySymbol("ExposureNeg2", "Exposure Neg2", "Other"),
        CategorySymbol("ExposurePlus1", "Exposure Plus1", "Other"),
        CategorySymbol("ExposurePlus2", "Exposure Plus2", "Other"),
        CategorySymbol("ExposureZero", "Exposure Zero", "Other"),
        CategorySymbol("Extension", "Extension", "Other"),
        CategorySymbol("ExtensionOff", "Extension Off", "Other"),
        CategorySymbol("Face", "Face", "People"),
        CategorySymbol("Face2", "Face2", "Other"),
        CategorySymbol("Face3", "Face3", "Other"),
        CategorySymbol("Face4", "Face4", "Other"),
        CategorySymbol("Face5", "Face5", "Other"),
        CategorySymbol("Face6", "Face6", "Other"),
        CategorySymbol("FaceRetouchingNatural", "Face Retouching Natural", "People"),
        CategorySymbol("FaceRetouchingOff", "Face Retouching Off", "People"),
        CategorySymbol("Facebook", "Facebook", "Other"),
        CategorySymbol("FactCheck", "Fact Check", "Symbols"),
        CategorySymbol("Factory", "Factory", "Work & Devices"),
        CategorySymbol("FamilyRestroom", "Family Restroom", "People"),
        CategorySymbol("FastForward", "Fast Forward", "Other"),
        CategorySymbol("FastRewind", "Fast Rewind", "Other"),
        CategorySymbol("Fastfood", "Fastfood", "Food & Drink"),
        CategorySymbol("Favorite", "Favorite", "Common"),
        CategorySymbol("FavoriteBorder", "Favorite Border", "Symbols"),
        CategorySymbol("Fax", "Fax", "Other"),
        CategorySymbol("FeaturedPlayList", "Featured Play List", "Media & Art"),
        CategorySymbol("FeaturedVideo", "Featured Video", "Media & Art"),
        CategorySymbol("Feed", "Feed", "Other"),
        CategorySymbol("Feedback", "Feedback", "Other"),
        CategorySymbol("Female", "Female", "Other"),
        CategorySymbol("Fence", "Fence", "Other"),
        CategorySymbol("Festival", "Festival", "Leisure"),
        CategorySymbol("FiberDvr", "Fiber Dvr", "Other"),
        CategorySymbol("FiberManualRecord", "Fiber Manual Record", "Other"),
        CategorySymbol("FiberNew", "Fiber New", "Other"),
        CategorySymbol("FiberPin", "Fiber Pin", "Other"),
        CategorySymbol("FiberSmartRecord", "Fiber Smart Record", "Other"),
        CategorySymbol("FileCopy", "File Copy", "Other"),
        CategorySymbol("FileDownload", "File Download", "Symbols"),
        CategorySymbol("FileDownloadDone", "File Download Done", "Symbols"),
        CategorySymbol("FileDownloadOff", "File Download Off", "Symbols"),
        CategorySymbol("FileOpen", "File Open", "Other"),
        CategorySymbol("FilePresent", "File Present", "Other"),
        CategorySymbol("FileUpload", "File Upload", "Symbols"),
        CategorySymbol("Filter", "Filter", "Tools"),
        CategorySymbol("Filter1", "Filter1", "Other"),
        CategorySymbol("Filter2", "Filter2", "Other"),
        CategorySymbol("Filter3", "Filter3", "Other"),
        CategorySymbol("Filter4", "Filter4", "Other"),
        CategorySymbol("Filter5", "Filter5", "Other"),
        CategorySymbol("Filter6", "Filter6", "Other"),
        CategorySymbol("Filter7", "Filter7", "Other"),
        CategorySymbol("Filter8", "Filter8", "Other"),
        CategorySymbol("Filter9", "Filter9", "Other"),
        CategorySymbol("Filter9Plus", "Filter9 Plus", "Other"),
        CategorySymbol("FilterAlt", "Filter Alt", "Tools"),
        CategorySymbol("FilterAltOff", "Filter Alt Off", "Tools"),
        CategorySymbol("FilterBAndW", "Filter B And W", "Tools"),
        CategorySymbol("FilterCenterFocus", "Filter Center Focus", "Tools"),
        CategorySymbol("FilterDrama", "Filter Drama", "Tools"),
        CategorySymbol("FilterFrames", "Filter Frames", "Tools"),
        CategorySymbol("FilterHdr", "Filter Hdr", "Tools"),
        CategorySymbol("FilterList", "Filter List", "Tools"),
        CategorySymbol("FilterListOff", "Filter List Off", "Tools"),
        CategorySymbol("FilterNone", "Filter None", "Tools"),
        CategorySymbol("FilterTiltShift", "Filter Tilt Shift", "Tools"),
        CategorySymbol("FilterVintage", "Filter Vintage", "Tools"),
        CategorySymbol("FindInPage", "Find In Page", "Other"),
        CategorySymbol("FindReplace", "Find Replace", "Other"),
        CategorySymbol("Fingerprint", "Fingerprint", "Security"),
        CategorySymbol("FireExtinguisher", "Fire Extinguisher", "Nature & Weather"),
        CategorySymbol("FireHydrantAlt", "Fire Hydrant Alt", "Nature & Weather"),
        CategorySymbol("FireTruck", "Fire Truck", "Transport"),
        CategorySymbol("Fireplace", "Fireplace", "Leisure"),
        CategorySymbol("FirstPage", "First Page", "Other"),
        CategorySymbol("FitScreen", "Fit Screen", "Other"),
        CategorySymbol("Fitbit", "Fitbit", "Other"),
        CategorySymbol("FitnessCenter", "Fitness Center", "Common"),
        CategorySymbol("Flag", "Flag", "Other"),
        CategorySymbol("FlagCircle", "Flag Circle", "Symbols"),
        CategorySymbol("Flaky", "Flaky", "Other"),
        CategorySymbol("Flare", "Flare", "Other"),
        CategorySymbol("FlashAuto", "Flash Auto", "Tools"),
        CategorySymbol("FlashOff", "Flash Off", "Other"),
        CategorySymbol("FlashOn", "Flash On", "Other"),
        CategorySymbol("FlashlightOff", "Flashlight Off", "Other"),
        CategorySymbol("FlashlightOn", "Flashlight On", "Other"),
        CategorySymbol("Flatware", "Flatware", "Other"),
        CategorySymbol("Flight", "Flight", "Common"),
        CategorySymbol("FlightClass", "Flight Class", "Transport"),
        CategorySymbol("FlightLand", "Flight Land", "Transport"),
        CategorySymbol("FlightTakeoff", "Flight Takeoff", "Transport"),
        CategorySymbol("Flip", "Flip", "Other"),
        CategorySymbol("FlipCameraAndroid", "Flip Camera Android", "Work & Devices"),
        CategorySymbol("FlipCameraIos", "Flip Camera Ios", "Work & Devices"),
        CategorySymbol("FlipToBack", "Flip To Back", "Other"),
        CategorySymbol("FlipToFront", "Flip To Front", "Other"),
        CategorySymbol("Flood", "Flood", "Other"),
        CategorySymbol("Flourescent", "Flourescent", "Other"),
        CategorySymbol("Fluorescent", "Fluorescent", "Other"),
        CategorySymbol("FlutterDash", "Flutter Dash", "Other"),
        CategorySymbol("FmdBad", "Fmd Bad", "Other"),
        CategorySymbol("FmdGood", "Fmd Good", "Other"),
        CategorySymbol("Folder", "Folder", "Other"),
        CategorySymbol("FolderCopy", "Folder Copy", "Other"),
        CategorySymbol("FolderDelete", "Folder Delete", "Symbols"),
        CategorySymbol("FolderOff", "Folder Off", "Other"),
        CategorySymbol("FolderOpen", "Folder Open", "Other"),
        CategorySymbol("FolderShared", "Folder Shared", "Other"),
        CategorySymbol("FolderSpecial", "Folder Special", "Other"),
        CategorySymbol("FolderZip", "Folder Zip", "Other"),
        CategorySymbol("FollowTheSigns", "Follow The Signs", "Other"),
        CategorySymbol("FontDownload", "Font Download", "Symbols"),
        CategorySymbol("FontDownloadOff", "Font Download Off", "Symbols"),
        CategorySymbol("FoodBank", "Food Bank", "Food & Drink"),
        CategorySymbol("Forest", "Forest", "Nature & Weather"),
        CategorySymbol("ForkLeft", "Fork Left", "Other"),
        CategorySymbol("ForkRight", "Fork Right", "Other"),
        CategorySymbol("FormatAlignCenter", "Format Align Center", "Media & Art"),
        CategorySymbol("FormatAlignJustify", "Format Align Justify", "Media & Art"),
        CategorySymbol("FormatAlignLeft", "Format Align Left", "Media & Art"),
        CategorySymbol("FormatAlignRight", "Format Align Right", "Media & Art"),
        CategorySymbol("FormatBold", "Format Bold", "Media & Art"),
        CategorySymbol("FormatClear", "Format Clear", "Media & Art"),
        CategorySymbol("FormatColorFill", "Format Color Fill", "Media & Art"),
        CategorySymbol("FormatColorReset", "Format Color Reset", "Media & Art"),
        CategorySymbol("FormatColorText", "Format Color Text", "Media & Art"),
        CategorySymbol("FormatIndentDecrease", "Format Indent Decrease", "Media & Art"),
        CategorySymbol("FormatIndentIncrease", "Format Indent Increase", "Media & Art"),
        CategorySymbol("FormatItalic", "Format Italic", "Media & Art"),
        CategorySymbol("FormatLineSpacing", "Format Line Spacing", "Media & Art"),
        CategorySymbol("FormatListBulleted", "Format List Bulleted", "Media & Art"),
        CategorySymbol("FormatListNumbered", "Format List Numbered", "Media & Art"),
        CategorySymbol("FormatListNumberedRtl", "Format List Numbered Rtl", "Media & Art"),
        CategorySymbol("FormatOverline", "Format Overline", "Media & Art"),
        CategorySymbol("FormatPaint", "Format Paint", "Media & Art"),
        CategorySymbol("FormatQuote", "Format Quote", "Finance"),
        CategorySymbol("FormatShapes", "Format Shapes", "Media & Art"),
        CategorySymbol("FormatSize", "Format Size", "Media & Art"),
        CategorySymbol("FormatStrikethrough", "Format Strikethrough", "Media & Art"),
        CategorySymbol("FormatTextdirectionLToR", "Format Textdirection L To R", "Media & Art"),
        CategorySymbol("FormatTextdirectionRToL", "Format Textdirection R To L", "Media & Art"),
        CategorySymbol("FormatUnderlined", "Format Underlined", "Media & Art"),
        CategorySymbol("Fort", "Fort", "Other"),
        CategorySymbol("Forum", "Forum", "Communication"),
        CategorySymbol("Forward", "Forward", "Other"),
        CategorySymbol("Forward10", "Forward10", "Other"),
        CategorySymbol("Forward30", "Forward30", "Other"),
        CategorySymbol("Forward5", "Forward5", "Other"),
        CategorySymbol("ForwardToInbox", "Forward To Inbox", "Communication"),
        CategorySymbol("Foundation", "Foundation", "Home"),
        CategorySymbol("FreeBreakfast", "Free Breakfast", "Food & Drink"),
        CategorySymbol("FreeCancellation", "Free Cancellation", "Other"),
        CategorySymbol("FrontHand", "Front Hand", "Other"),
        CategorySymbol("Fullscreen", "Fullscreen", "Other"),
        CategorySymbol("FullscreenExit", "Fullscreen Exit", "Other"),
        CategorySymbol("Functions", "Functions", "Other"),
        CategorySymbol("GMobiledata", "G Mobiledata", "Other"),
        CategorySymbol("GTranslate", "G Translate", "Other"),
        CategorySymbol("Gamepad", "Gamepad", "Other"),
        CategorySymbol("Games", "Games", "Other"),
        CategorySymbol("Garage", "Garage", "Home"),
        CategorySymbol("GasMeter", "Gas Meter", "Transport"),
        CategorySymbol("Gavel", "Gavel", "Other"),
        CategorySymbol("GeneratingTokens", "Generating Tokens", "Other"),
        CategorySymbol("Gesture", "Gesture", "Other"),
        CategorySymbol("GetApp", "Get App", "Other"),
        CategorySymbol("Gif", "Gif", "Other"),
        CategorySymbol("GifBox", "Gif Box", "Other"),
        CategorySymbol("Girl", "Girl", "People"),
        CategorySymbol("Gite", "Gite", "Other"),
        CategorySymbol("GolfCourse", "Golf Course", "Leisure"),
        CategorySymbol("GppBad", "Gpp Bad", "Security"),
        CategorySymbol("GppGood", "Gpp Good", "Security"),
        CategorySymbol("GppMaybe", "Gpp Maybe", "Security"),
        CategorySymbol("GpsFixed", "Gps Fixed", "Other"),
        CategorySymbol("GpsNotFixed", "Gps Not Fixed", "Other"),
        CategorySymbol("GpsOff", "Gps Off", "Other"),
        CategorySymbol("Grade", "Grade", "Other"),
        CategorySymbol("Gradient", "Gradient", "Other"),
        CategorySymbol("Grading", "Grading", "Other"),
        CategorySymbol("Grain", "Grain", "Other"),
        CategorySymbol("GraphicEq", "Graphic Eq", "Media & Art"),
        CategorySymbol("Grass", "Grass", "Nature & Weather"),
        CategorySymbol("Grid3x3", "Grid3x3", "Other"),
        CategorySymbol("Grid4x4", "Grid4x4", "Other"),
        CategorySymbol("GridGoldenratio", "Grid Goldenratio", "Other"),
        CategorySymbol("GridOff", "Grid Off", "Other"),
        CategorySymbol("GridOn", "Grid On", "Other"),
        CategorySymbol("GridView", "Grid View", "Other"),
        CategorySymbol("Group", "Group", "People"),
        CategorySymbol("GroupAdd", "Group Add", "People"),
        CategorySymbol("GroupOff", "Group Off", "People"),
        CategorySymbol("GroupRemove", "Group Remove", "People"),
        CategorySymbol("GroupWork", "Group Work", "Work & Devices"),
        CategorySymbol("Groups", "Groups", "Other"),
        CategorySymbol("Groups2", "Groups2", "Other"),
        CategorySymbol("Groups3", "Groups3", "Other"),
        CategorySymbol("HMobiledata", "H Mobiledata", "Other"),
        CategorySymbol("HPlusMobiledata", "H Plus Mobiledata", "Other"),
        CategorySymbol("Hail", "Hail", "Other"),
        CategorySymbol("Handshake", "Handshake", "Other"),
        CategorySymbol("Handyman", "Handyman", "Home"),
        CategorySymbol("Hardware", "Hardware", "Tools"),
        CategorySymbol("Hd", "Hd", "Other"),
        CategorySymbol("HdrAuto", "Hdr Auto", "Tools"),
        CategorySymbol("HdrAutoSelect", "Hdr Auto Select", "Tools"),
        CategorySymbol("HdrEnhancedSelect", "Hdr Enhanced Select", "Other"),
        CategorySymbol("HdrOff", "Hdr Off", "Other"),
        CategorySymbol("HdrOffSelect", "Hdr Off Select", "Other"),
        CategorySymbol("HdrOn", "Hdr On", "Other"),
        CategorySymbol("HdrOnSelect", "Hdr On Select", "Other"),
        CategorySymbol("HdrPlus", "Hdr Plus", "Other"),
        CategorySymbol("HdrStrong", "Hdr Strong", "Other"),
        CategorySymbol("HdrWeak", "Hdr Weak", "Other"),
        CategorySymbol("Headphones", "Headphones", "Media & Art"),
        CategorySymbol("HeadphonesBattery", "Headphones Battery", "Media & Art"),
        CategorySymbol("Headset", "Headset", "Other"),
        CategorySymbol("HeadsetMic", "Headset Mic", "Media & Art"),
        CategorySymbol("HeadsetOff", "Headset Off", "Other"),
        CategorySymbol("Healing", "Healing", "Health"),
        CategorySymbol("HealthAndSafety", "Health And Safety", "Health"),
        CategorySymbol("Hearing", "Hearing", "Other"),
        CategorySymbol("HearingDisabled", "Hearing Disabled", "Other"),
        CategorySymbol("HeartBroken", "Heart Broken", "Health"),
        CategorySymbol("HeatPump", "Heat Pump", "Other"),
        CategorySymbol("Height", "Height", "Other"),
        CategorySymbol("Help", "Help", "Symbols"),
        CategorySymbol("HelpCenter", "Help Center", "Symbols"),
        CategorySymbol("HelpOutline", "Help Outline", "Symbols"),
        CategorySymbol("Hevc", "Hevc", "Other"),
        CategorySymbol("Hexagon", "Hexagon", "Other"),
        CategorySymbol("HideImage", "Hide Image", "Other"),
        CategorySymbol("HideSource", "Hide Source", "Other"),
        CategorySymbol("HighQuality", "High Quality", "Other"),
        CategorySymbol("Highlight", "Highlight", "Other"),
        CategorySymbol("HighlightAlt", "Highlight Alt", "Other"),
        CategorySymbol("HighlightOff", "Highlight Off", "Other"),
        CategorySymbol("Hiking", "Hiking", "Leisure"),
        CategorySymbol("History", "History", "Other"),
        CategorySymbol("HistoryEdu", "History Edu", "Other"),
        CategorySymbol("HistoryToggleOff", "History Toggle Off", "Symbols"),
        CategorySymbol("Hive", "Hive", "Other"),
        CategorySymbol("Hls", "Hls", "Other"),
        CategorySymbol("HlsOff", "Hls Off", "Other"),
        CategorySymbol("HolidayVillage", "Holiday Village", "Other"),
        CategorySymbol("Home", "Home", "Common"),
        CategorySymbol("HomeMax", "Home Max", "Home"),
        CategorySymbol("HomeMini", "Home Mini", "Home"),
        CategorySymbol("HomeRepairService", "Home Repair Service", "Home"),
        CategorySymbol("HomeWork", "Home Work", "Home"),
        CategorySymbol("HorizontalDistribute", "Horizontal Distribute", "Other"),
        CategorySymbol("HorizontalRule", "Horizontal Rule", "Other"),
        CategorySymbol("HorizontalSplit", "Horizontal Split", "Other"),
        CategorySymbol("HotTub", "Hot Tub", "Other"),
        CategorySymbol("Hotel", "Hotel", "Travel"),
        CategorySymbol("HotelClass", "Hotel Class", "Travel"),
        CategorySymbol("HourglassBottom", "Hourglass Bottom", "Other"),
        CategorySymbol("HourglassDisabled", "Hourglass Disabled", "Other"),
        CategorySymbol("HourglassEmpty", "Hourglass Empty", "Other"),
        CategorySymbol("HourglassFull", "Hourglass Full", "Other"),
        CategorySymbol("HourglassTop", "Hourglass Top", "Other"),
        CategorySymbol("House", "House", "Home"),
        CategorySymbol("HouseSiding", "House Siding", "Home"),
        CategorySymbol("Houseboat", "Houseboat", "Other"),
        CategorySymbol("HowToReg", "How To Reg", "Other"),
        CategorySymbol("HowToVote", "How To Vote", "Other"),
        CategorySymbol("Html", "Html", "Other"),
        CategorySymbol("Http", "Http", "Other"),
        CategorySymbol("Https", "Https", "Other"),
        CategorySymbol("Hub", "Hub", "Other"),
        CategorySymbol("Hvac", "Hvac", "Other"),
        CategorySymbol("IceSkating", "Ice Skating", "Other"),
        CategorySymbol("Icecream", "Icecream", "Food & Drink"),
        CategorySymbol("Image", "Image", "Other"),
        CategorySymbol("ImageAspectRatio", "Image Aspect Ratio", "Other"),
        CategorySymbol("ImageNotSupported", "Image Not Supported", "Other"),
        CategorySymbol("ImageSearch", "Image Search", "Symbols"),
        CategorySymbol("ImagesearchRoller", "Imagesearch Roller", "Other"),
        CategorySymbol("ImportContacts", "Import Contacts", "Other"),
        CategorySymbol("ImportExport", "Import Export", "Other"),
        CategorySymbol("ImportantDevices", "Important Devices", "Work & Devices"),
        CategorySymbol("Inbox", "Inbox", "Communication"),
        CategorySymbol("IncompleteCircle", "Incomplete Circle", "Symbols"),
        CategorySymbol("IndeterminateCheckBox", "Indeterminate Check Box", "Symbols"),
        CategorySymbol("Info", "Info", "Common"),
        CategorySymbol("Input", "Input", "Other"),
        CategorySymbol("InsertChart", "Insert Chart", "Finance"),
        CategorySymbol("InsertChartOutlined", "Insert Chart Outlined", "Finance"),
        CategorySymbol("InsertComment", "Insert Comment", "Communication"),
        CategorySymbol("InsertDriveFile", "Insert Drive File", "Other"),
        CategorySymbol("InsertEmoticon", "Insert Emoticon", "Other"),
        CategorySymbol("InsertInvitation", "Insert Invitation", "Other"),
        CategorySymbol("InsertLink", "Insert Link", "Other"),
        CategorySymbol("InsertPageBreak", "Insert Page Break", "Other"),
        CategorySymbol("InsertPhoto", "Insert Photo", "Media & Art"),
        CategorySymbol("Insights", "Insights", "Other"),
        CategorySymbol("InstallDesktop", "Install Desktop", "Other"),
        CategorySymbol("InstallMobile", "Install Mobile", "Other"),
        CategorySymbol("IntegrationInstructions", "Integration Instructions", "Other"),
        CategorySymbol("Interests", "Interests", "Other"),
        CategorySymbol("InterpreterMode", "Interpreter Mode", "Other"),
        CategorySymbol("Inventory", "Inventory", "Other"),
        CategorySymbol("Inventory2", "Inventory2", "Common"),
        CategorySymbol("InvertColors", "Invert Colors", "Other"),
        CategorySymbol("InvertColorsOff", "Invert Colors Off", "Other"),
        CategorySymbol("IosShare", "Ios Share", "Symbols"),
        CategorySymbol("Iron", "Iron", "Other"),
        CategorySymbol("Iso", "Iso", "Other"),
        CategorySymbol("Javascript", "Javascript", "Other"),
        CategorySymbol("JoinFull", "Join Full", "Other"),
        CategorySymbol("JoinInner", "Join Inner", "Other"),
        CategorySymbol("JoinLeft", "Join Left", "Other"),
        CategorySymbol("JoinRight", "Join Right", "Other"),
        CategorySymbol("Kayaking", "Kayaking", "Other"),
        CategorySymbol("KebabDining", "Kebab Dining", "Food & Drink"),
        CategorySymbol("Key", "Key", "Security"),
        CategorySymbol("KeyOff", "Key Off", "Security"),
        CategorySymbol("Keyboard", "Keyboard", "Symbols"),
        CategorySymbol("KeyboardAlt", "Keyboard Alt", "Symbols"),
        CategorySymbol("KeyboardArrowDown", "Keyboard Arrow Down", "Symbols"),
        CategorySymbol("KeyboardArrowLeft", "Keyboard Arrow Left", "Symbols"),
        CategorySymbol("KeyboardArrowRight", "Keyboard Arrow Right", "Symbols"),
        CategorySymbol("KeyboardArrowUp", "Keyboard Arrow Up", "Symbols"),
        CategorySymbol("KeyboardBackspace", "Keyboard Backspace", "Symbols"),
        CategorySymbol("KeyboardCapslock", "Keyboard Capslock", "Symbols"),
        CategorySymbol("KeyboardCommandKey", "Keyboard Command Key", "Security"),
        CategorySymbol("KeyboardControlKey", "Keyboard Control Key", "Security"),
        CategorySymbol("KeyboardDoubleArrowDown", "Keyboard Double Arrow Down", "Symbols"),
        CategorySymbol("KeyboardDoubleArrowLeft", "Keyboard Double Arrow Left", "Symbols"),
        CategorySymbol("KeyboardDoubleArrowRight", "Keyboard Double Arrow Right", "Symbols"),
        CategorySymbol("KeyboardDoubleArrowUp", "Keyboard Double Arrow Up", "Symbols"),
        CategorySymbol("KeyboardHide", "Keyboard Hide", "Symbols"),
        CategorySymbol("KeyboardOptionKey", "Keyboard Option Key", "Security"),
        CategorySymbol("KeyboardReturn", "Keyboard Return", "Symbols"),
        CategorySymbol("KeyboardTab", "Keyboard Tab", "Symbols"),
        CategorySymbol("KeyboardVoice", "Keyboard Voice", "Symbols"),
        CategorySymbol("KingBed", "King Bed", "Home"),
        CategorySymbol("Kitchen", "Kitchen", "Food & Drink"),
        CategorySymbol("Kitesurfing", "Kitesurfing", "Other"),
        CategorySymbol("Label", "Label", "Common"),
        CategorySymbol("LabelImportant", "Label Important", "Other"),
        CategorySymbol("LabelOff", "Label Off", "Other"),
        CategorySymbol("Lan", "Lan", "Other"),
        CategorySymbol("Landscape", "Landscape", "Nature & Weather"),
        CategorySymbol("Landslide", "Landslide", "Other"),
        CategorySymbol("Language", "Language", "Common"),
        CategorySymbol("Laptop", "Laptop", "Work & Devices"),
        CategorySymbol("LaptopChromebook", "Laptop Chromebook", "Work & Devices"),
        CategorySymbol("LaptopMac", "Laptop Mac", "Work & Devices"),
        CategorySymbol("LaptopWindows", "Laptop Windows", "Work & Devices"),
        CategorySymbol("LastPage", "Last Page", "Other"),
        CategorySymbol("Launch", "Launch", "Other"),
        CategorySymbol("Layers", "Layers", "Other"),
        CategorySymbol("LayersClear", "Layers Clear", "Other"),
        CategorySymbol("Leaderboard", "Leaderboard", "Other"),
        CategorySymbol("LeakAdd", "Leak Add", "Symbols"),
        CategorySymbol("LeakRemove", "Leak Remove", "Symbols"),
        CategorySymbol("LeaveBagsAtHome", "Leave Bags At Home", "Home"),
        CategorySymbol("LegendToggle", "Legend Toggle", "Symbols"),
        CategorySymbol("Lens", "Lens", "Other"),
        CategorySymbol("LensBlur", "Lens Blur", "Other"),
        CategorySymbol("LibraryAdd", "Library Add", "Media & Art"),
        CategorySymbol("LibraryAddCheck", "Library Add Check", "Media & Art"),
        CategorySymbol("LibraryBooks", "Library Books", "Media & Art"),
        CategorySymbol("LibraryMusic", "Library Music", "Leisure"),
        CategorySymbol("Light", "Light", "Other"),
        CategorySymbol("LightMode", "Light Mode", "Other"),
        CategorySymbol("Lightbulb", "Lightbulb", "Common"),
        CategorySymbol("LightbulbCircle", "Lightbulb Circle", "Home"),
        CategorySymbol("LineAxis", "Line Axis", "Other"),
        CategorySymbol("LineStyle", "Line Style", "Other"),
        CategorySymbol("LineWeight", "Line Weight", "Other"),
        CategorySymbol("LinearScale", "Linear Scale", "Other"),
        CategorySymbol("Link", "Link", "Other"),
        CategorySymbol("LinkOff", "Link Off", "Other"),
        CategorySymbol("LinkedCamera", "Linked Camera", "Work & Devices"),
        CategorySymbol("Liquor", "Liquor", "Food & Drink"),
        CategorySymbol("List", "List", "Common"),
        CategorySymbol("ListAlt", "List Alt", "Other"),
        CategorySymbol("LiveHelp", "Live Help", "Symbols"),
        CategorySymbol("LiveTv", "Live Tv", "Media & Art"),
        CategorySymbol("Living", "Living", "Other"),
        CategorySymbol("LocalActivity", "Local Activity", "Shopping"),
        CategorySymbol("LocalAirport", "Local Airport", "Shopping"),
        CategorySymbol("LocalAtm", "Local Atm", "Shopping"),
        CategorySymbol("LocalBar", "Local Bar", "Food & Drink"),
        CategorySymbol("LocalCafe", "Local Cafe", "Common"),
        CategorySymbol("LocalCarWash", "Local Car Wash", "Shopping"),
        CategorySymbol("LocalConvenienceStore", "Local Convenience Store", "Shopping"),
        CategorySymbol("LocalDining", "Local Dining", "Food & Drink"),
        CategorySymbol("LocalDrink", "Local Drink", "Shopping"),
        CategorySymbol("LocalFireDepartment", "Local Fire Department", "Shopping"),
        CategorySymbol("LocalFlorist", "Local Florist", "Shopping"),
        CategorySymbol("LocalGasStation", "Local Gas Station", "Common"),
        CategorySymbol("LocalGroceryStore", "Local Grocery Store", "Food & Drink"),
        CategorySymbol("LocalHospital", "Local Hospital", "Common"),
        CategorySymbol("LocalHotel", "Local Hotel", "Shopping"),
        CategorySymbol("LocalLaundryService", "Local Laundry Service", "Shopping"),
        CategorySymbol("LocalLibrary", "Local Library", "Shopping"),
        CategorySymbol("LocalMall", "Local Mall", "Shopping"),
        CategorySymbol("LocalMovies", "Local Movies", "Shopping"),
        CategorySymbol("LocalOffer", "Local Offer", "Shopping"),
        CategorySymbol("LocalParking", "Local Parking", "Shopping"),
        CategorySymbol("LocalPharmacy", "Local Pharmacy", "Shopping"),
        CategorySymbol("LocalPhone", "Local Phone", "Shopping"),
        CategorySymbol("LocalPizza", "Local Pizza", "Food & Drink"),
        CategorySymbol("LocalPlay", "Local Play", "Shopping"),
        CategorySymbol("LocalPolice", "Local Police", "Shopping"),
        CategorySymbol("LocalPostOffice", "Local Post Office", "Shopping"),
        CategorySymbol("LocalPrintshop", "Local Printshop", "Shopping"),
        CategorySymbol("LocalSee", "Local See", "Shopping"),
        CategorySymbol("LocalShipping", "Local Shipping", "Shopping"),
        CategorySymbol("LocalTaxi", "Local Taxi", "Shopping"),
        CategorySymbol("LocationCity", "Location City", "Other"),
        CategorySymbol("LocationDisabled", "Location Disabled", "Other"),
        CategorySymbol("LocationOff", "Location Off", "Other"),
        CategorySymbol("LocationOn", "Location On", "Other"),
        CategorySymbol("LocationSearching", "Location Searching", "Other"),
        CategorySymbol("Lock", "Lock", "Common"),
        CategorySymbol("LockClock", "Lock Clock", "Security"),
        CategorySymbol("LockOpen", "Lock Open", "Security"),
        CategorySymbol("LockPerson", "Lock Person", "People"),
        CategorySymbol("LockReset", "Lock Reset", "Security"),
        CategorySymbol("Login", "Login", "Other"),
        CategorySymbol("LogoDev", "Logo Dev", "Other"),
        CategorySymbol("Logout", "Logout", "Other"),
        CategorySymbol("Looks", "Looks", "Symbols"),
        CategorySymbol("Looks3", "Looks3", "Other"),
        CategorySymbol("Looks4", "Looks4", "Other"),
        CategorySymbol("Looks5", "Looks5", "Other"),
        CategorySymbol("Looks6", "Looks6", "Other"),
        CategorySymbol("LooksOne", "Looks One", "Symbols"),
        CategorySymbol("LooksTwo", "Looks Two", "Symbols"),
        CategorySymbol("Loop", "Loop", "Other"),
        CategorySymbol("Loupe", "Loupe", "Other"),
        CategorySymbol("LowPriority", "Low Priority", "Other"),
        CategorySymbol("Loyalty", "Loyalty", "Other"),
        CategorySymbol("LteMobiledata", "Lte Mobiledata", "Other"),
        CategorySymbol("LtePlusMobiledata", "Lte Plus Mobiledata", "Other"),
        CategorySymbol("Luggage", "Luggage", "Travel"),
        CategorySymbol("LunchDining", "Lunch Dining", "Food & Drink"),
        CategorySymbol("Lyrics", "Lyrics", "Other"),
        CategorySymbol("MacroOff", "Macro Off", "Other"),
        CategorySymbol("Mail", "Mail", "Communication"),
        CategorySymbol("MailLock", "Mail Lock", "Communication"),
        CategorySymbol("MailOutline", "Mail Outline", "Communication"),
        CategorySymbol("Male", "Male", "Other"),
        CategorySymbol("Man", "Man", "People"),
        CategorySymbol("Man2", "Man2", "Other"),
        CategorySymbol("Man3", "Man3", "Other"),
        CategorySymbol("Man4", "Man4", "Other"),
        CategorySymbol("ManageAccounts", "Manage Accounts", "Other"),
        CategorySymbol("ManageHistory", "Manage History", "Other"),
        CategorySymbol("ManageSearch", "Manage Search", "Symbols"),
        CategorySymbol("Map", "Map", "Travel"),
        CategorySymbol("MapsHomeWork", "Maps Home Work", "Home"),
        CategorySymbol("MapsUgc", "Maps Ugc", "Other"),
        CategorySymbol("Margin", "Margin", "Other"),
        CategorySymbol("MarkAsUnread", "Mark As Unread", "Other"),
        CategorySymbol("MarkChatRead", "Mark Chat Read", "Communication"),
        CategorySymbol("MarkChatUnread", "Mark Chat Unread", "Communication"),
        CategorySymbol("MarkEmailRead", "Mark Email Read", "Communication"),
        CategorySymbol("MarkEmailUnread", "Mark Email Unread", "Communication"),
        CategorySymbol("MarkUnreadChatAlt", "Mark Unread Chat Alt", "Communication"),
        CategorySymbol("Markunread", "Markunread", "Other"),
        CategorySymbol("MarkunreadMailbox", "Markunread Mailbox", "Other"),
        CategorySymbol("Masks", "Masks", "Health"),
        CategorySymbol("Maximize", "Maximize", "Other"),
        CategorySymbol("MediaBluetoothOff", "Media Bluetooth Off", "Other"),
        CategorySymbol("MediaBluetoothOn", "Media Bluetooth On", "Other"),
        CategorySymbol("Mediation", "Mediation", "Other"),
        CategorySymbol("MedicalInformation", "Medical Information", "Health"),
        CategorySymbol("MedicalServices", "Medical Services", "Health"),
        CategorySymbol("Medication", "Medication", "Common"),
        CategorySymbol("MeetingRoom", "Meeting Room", "Work & Devices"),
        CategorySymbol("Memory", "Memory", "Work & Devices"),
        CategorySymbol("Menu", "Menu", "Common"),
        CategorySymbol("MenuBook", "Menu Book", "Common"),
        CategorySymbol("MenuOpen", "Menu Open", "Symbols"),
        CategorySymbol("Merge", "Merge", "Other"),
        CategorySymbol("MergeType", "Merge Type", "Other"),
        CategorySymbol("Message", "Message", "Communication"),
        CategorySymbol("Mic", "Mic", "Media & Art"),
        CategorySymbol("MicExternalOff", "Mic External Off", "Media & Art"),
        CategorySymbol("MicExternalOn", "Mic External On", "Media & Art"),
        CategorySymbol("MicNone", "Mic None", "Media & Art"),
        CategorySymbol("MicOff", "Mic Off", "Media & Art"),
        CategorySymbol("Microwave", "Microwave", "Home"),
        CategorySymbol("MilitaryTech", "Military Tech", "Other"),
        CategorySymbol("Minimize", "Minimize", "Other"),
        CategorySymbol("MinorCrash", "Minor Crash", "Other"),
        CategorySymbol("MiscellaneousServices", "Miscellaneous Services", "Other"),
        CategorySymbol("MissedVideoCall", "Missed Video Call", "Communication"),
        CategorySymbol("Mms", "Mms", "Other"),
        CategorySymbol("MobileFriendly", "Mobile Friendly", "Other"),
        CategorySymbol("MobileOff", "Mobile Off", "Other"),
        CategorySymbol("MobileScreenShare", "Mobile Screen Share", "Symbols"),
        CategorySymbol("MobiledataOff", "Mobiledata Off", "Other"),
        CategorySymbol("Mode", "Mode", "Other"),
        CategorySymbol("ModeComment", "Mode Comment", "Communication"),
        CategorySymbol("ModeEdit", "Mode Edit", "Symbols"),
        CategorySymbol("ModeEditOutline", "Mode Edit Outline", "Symbols"),
        CategorySymbol("ModeFanOff", "Mode Fan Off", "Other"),
        CategorySymbol("ModeNight", "Mode Night", "Other"),
        CategorySymbol("ModeOfTravel", "Mode Of Travel", "Travel"),
        CategorySymbol("ModeStandby", "Mode Standby", "Other"),
        CategorySymbol("ModelTraining", "Model Training", "Other"),
        CategorySymbol("MonetizationOn", "Monetization On", "Other"),
        CategorySymbol("Money", "Money", "Finance"),
        CategorySymbol("MoneyOff", "Money Off", "Finance"),
        CategorySymbol("MoneyOffCsred", "Money Off Csred", "Finance"),
        CategorySymbol("Monitor", "Monitor", "Health"),
        CategorySymbol("MonitorHeart", "Monitor Heart", "Health"),
        CategorySymbol("MonitorWeight", "Monitor Weight", "Health"),
        CategorySymbol("MonochromePhotos", "Monochrome Photos", "Other"),
        CategorySymbol("Mood", "Mood", "People"),
        CategorySymbol("MoodBad", "Mood Bad", "People"),
        CategorySymbol("Moped", "Moped", "Other"),
        CategorySymbol("More", "More", "Symbols"),
        CategorySymbol("MoreHoriz", "More Horiz", "Common"),
        CategorySymbol("MoreTime", "More Time", "Symbols"),
        CategorySymbol("MoreVert", "More Vert", "Common"),
        CategorySymbol("Mosque", "Mosque", "Other"),
        CategorySymbol("MotionPhotosAuto", "Motion Photos Auto", "Tools"),
        CategorySymbol("MotionPhotosOff", "Motion Photos Off", "Other"),
        CategorySymbol("MotionPhotosOn", "Motion Photos On", "Other"),
        CategorySymbol("MotionPhotosPause", "Motion Photos Pause", "Media & Art"),
        CategorySymbol("MotionPhotosPaused", "Motion Photos Paused", "Other"),
        CategorySymbol("Motorcycle", "Motorcycle", "Transport"),
        CategorySymbol("Mouse", "Mouse", "Other"),
        CategorySymbol("MoveDown", "Move Down", "Other"),
        CategorySymbol("MoveToInbox", "Move To Inbox", "Communication"),
        CategorySymbol("MoveUp", "Move Up", "Other"),
        CategorySymbol("Movie", "Movie", "Common"),
        CategorySymbol("MovieCreation", "Movie Creation", "Leisure"),
        CategorySymbol("MovieFilter", "Movie Filter", "Leisure"),
        CategorySymbol("Moving", "Moving", "Other"),
        CategorySymbol("Mp", "Mp", "Other"),
        CategorySymbol("MultilineChart", "Multiline Chart", "Finance"),
        CategorySymbol("MultipleStop", "Multiple Stop", "Other"),
        CategorySymbol("Museum", "Museum", "Leisure"),
        CategorySymbol("MusicNote", "Music Note", "Leisure"),
        CategorySymbol("MusicOff", "Music Off", "Leisure"),
        CategorySymbol("MusicVideo", "Music Video", "Leisure"),
        CategorySymbol("MyLocation", "My Location", "Other"),
        CategorySymbol("Nat", "Nat", "Other"),
        CategorySymbol("Nature", "Nature", "Other"),
        CategorySymbol("NaturePeople", "Nature People", "People"),
        CategorySymbol("NavigateBefore", "Navigate Before", "Other"),
        CategorySymbol("NavigateNext", "Navigate Next", "Other"),
        CategorySymbol("Navigation", "Navigation", "Other"),
        CategorySymbol("NearMe", "Near Me", "Other"),
        CategorySymbol("NearMeDisabled", "Near Me Disabled", "Other"),
        CategorySymbol("NearbyError", "Nearby Error", "Symbols"),
        CategorySymbol("NearbyOff", "Nearby Off", "Other"),
        CategorySymbol("NestCamWiredStand", "Nest Cam Wired Stand", "Other"),
        CategorySymbol("NetworkCell", "Network Cell", "Communication"),
        CategorySymbol("NetworkCheck", "Network Check", "Communication"),
        CategorySymbol("NetworkLocked", "Network Locked", "Communication"),
        CategorySymbol("NetworkPing", "Network Ping", "Communication"),
        CategorySymbol("NetworkWifi", "Network Wifi", "Communication"),
        CategorySymbol("NetworkWifi1Bar", "Network Wifi1 Bar", "Food & Drink"),
        CategorySymbol("NetworkWifi2Bar", "Network Wifi2 Bar", "Food & Drink"),
        CategorySymbol("NetworkWifi3Bar", "Network Wifi3 Bar", "Food & Drink"),
        CategorySymbol("NewLabel", "New Label", "Other"),
        CategorySymbol("NewReleases", "New Releases", "Other"),
        CategorySymbol("Newspaper", "Newspaper", "Other"),
        CategorySymbol("NextPlan", "Next Plan", "Other"),
        CategorySymbol("NextWeek", "Next Week", "Other"),
        CategorySymbol("Nfc", "Nfc", "Other"),
        CategorySymbol("NightShelter", "Night Shelter", "Other"),
        CategorySymbol("Nightlife", "Nightlife", "Other"),
        CategorySymbol("Nightlight", "Nightlight", "Other"),
        CategorySymbol("NightlightRound", "Nightlight Round", "Other"),
        CategorySymbol("NightsStay", "Nights Stay", "Other"),
        CategorySymbol("NoAccounts", "No Accounts", "Other"),
        CategorySymbol("NoAdultContent", "No Adult Content", "Other"),
        CategorySymbol("NoBackpack", "No Backpack", "Other"),
        CategorySymbol("NoCell", "No Cell", "Other"),
        CategorySymbol("NoCrash", "No Crash", "Other"),
        CategorySymbol("NoDrinks", "No Drinks", "Other"),
        CategorySymbol("NoEncryption", "No Encryption", "Other"),
        CategorySymbol("NoEncryptionGmailerrorred", "No Encryption Gmailerrorred", "Other"),
        CategorySymbol("NoFlash", "No Flash", "Other"),
        CategorySymbol("NoFood", "No Food", "Food & Drink"),
        CategorySymbol("NoLuggage", "No Luggage", "Travel"),
        CategorySymbol("NoMeals", "No Meals", "Other"),
        CategorySymbol("NoMeetingRoom", "No Meeting Room", "Work & Devices"),
        CategorySymbol("NoPhotography", "No Photography", "Other"),
        CategorySymbol("NoSim", "No Sim", "Other"),
        CategorySymbol("NoStroller", "No Stroller", "Other"),
        CategorySymbol("NoTransfer", "No Transfer", "Other"),
        CategorySymbol("NoiseAware", "Noise Aware", "Other"),
        CategorySymbol("NoiseControlOff", "Noise Control Off", "Other"),
        CategorySymbol("NordicWalking", "Nordic Walking", "Other"),
        CategorySymbol("North", "North", "Other"),
        CategorySymbol("NorthEast", "North East", "Other"),
        CategorySymbol("NorthWest", "North West", "Other"),
        CategorySymbol("NotAccessible", "Not Accessible", "Other"),
        CategorySymbol("NotInterested", "Not Interested", "Other"),
        CategorySymbol("NotListedLocation", "Not Listed Location", "Other"),
        CategorySymbol("NotStarted", "Not Started", "Other"),
        CategorySymbol("Note", "Note", "Other"),
        CategorySymbol("NoteAdd", "Note Add", "Symbols"),
        CategorySymbol("NoteAlt", "Note Alt", "Other"),
        CategorySymbol("Notes", "Notes", "Other"),
        CategorySymbol("NotificationAdd", "Notification Add", "Communication"),
        CategorySymbol("NotificationImportant", "Notification Important", "Communication"),
        CategorySymbol("Notifications", "Notifications", "Common"),
        CategorySymbol("NotificationsActive", "Notifications Active", "Other"),
        CategorySymbol("NotificationsNone", "Notifications None", "Other"),
        CategorySymbol("NotificationsOff", "Notifications Off", "Other"),
        CategorySymbol("NotificationsPaused", "Notifications Paused", "Other"),
        CategorySymbol("Numbers", "Numbers", "Other"),
        CategorySymbol("OfflineBolt", "Offline Bolt", "Home"),
        CategorySymbol("OfflinePin", "Offline Pin", "Other"),
        CategorySymbol("OfflineShare", "Offline Share", "Symbols"),
        CategorySymbol("OilBarrel", "Oil Barrel", "Other"),
        CategorySymbol("OnDeviceTraining", "On Device Training", "Other"),
        CategorySymbol("OndemandVideo", "Ondemand Video", "Media & Art"),
        CategorySymbol("OnlinePrediction", "Online Prediction", "Other"),
        CategorySymbol("Opacity", "Opacity", "Other"),
        CategorySymbol("OpenInBrowser", "Open In Browser", "Other"),
        CategorySymbol("OpenInFull", "Open In Full", "Other"),
        CategorySymbol("OpenInNew", "Open In New", "Other"),
        CategorySymbol("OpenInNewOff", "Open In New Off", "Other"),
        CategorySymbol("OpenWith", "Open With", "Other"),
        CategorySymbol("OtherHouses", "Other Houses", "Other"),
        CategorySymbol("Outbond", "Outbond", "Other"),
        CategorySymbol("Outbound", "Outbound", "Other"),
        CategorySymbol("Outbox", "Outbox", "Other"),
        CategorySymbol("OutdoorGrill", "Outdoor Grill", "Other"),
        CategorySymbol("Outlet", "Outlet", "Other"),
        CategorySymbol("OutlinedFlag", "Outlined Flag", "Other"),
        CategorySymbol("Output", "Output", "Other"),
        CategorySymbol("Padding", "Padding", "Other"),
        CategorySymbol("Pages", "Pages", "Other"),
        CategorySymbol("Pageview", "Pageview", "Other"),
        CategorySymbol("Paid", "Paid", "Finance"),
        CategorySymbol("Palette", "Palette", "Leisure"),
        CategorySymbol("PanTool", "Pan Tool", "Other"),
        CategorySymbol("PanToolAlt", "Pan Tool Alt", "Other"),
        CategorySymbol("Panorama", "Panorama", "Other"),
        CategorySymbol("PanoramaFishEye", "Panorama Fish Eye", "Other"),
        CategorySymbol("PanoramaHorizontal", "Panorama Horizontal", "Other"),
        CategorySymbol("PanoramaHorizontalSelect", "Panorama Horizontal Select", "Other"),
        CategorySymbol("PanoramaPhotosphere", "Panorama Photosphere", "Other"),
        CategorySymbol("PanoramaPhotosphereSelect", "Panorama Photosphere Select", "Other"),
        CategorySymbol("PanoramaVertical", "Panorama Vertical", "Other"),
        CategorySymbol("PanoramaVerticalSelect", "Panorama Vertical Select", "Other"),
        CategorySymbol("PanoramaWideAngle", "Panorama Wide Angle", "Other"),
        CategorySymbol("PanoramaWideAngleSelect", "Panorama Wide Angle Select", "Other"),
        CategorySymbol("Paragliding", "Paragliding", "Other"),
        CategorySymbol("Park", "Park", "Leisure"),
        CategorySymbol("PartyMode", "Party Mode", "Leisure"),
        CategorySymbol("Password", "Password", "Security"),
        CategorySymbol("Pattern", "Pattern", "Other"),
        CategorySymbol("Pause", "Pause", "Media & Art"),
        CategorySymbol("PauseCircle", "Pause Circle", "Media & Art"),
        CategorySymbol("PauseCircleFilled", "Pause Circle Filled", "Media & Art"),
        CategorySymbol("PauseCircleOutline", "Pause Circle Outline", "Media & Art"),
        CategorySymbol("PausePresentation", "Pause Presentation", "Work & Devices"),
        CategorySymbol("Payment", "Payment", "Finance"),
        CategorySymbol("Payments", "Payments", "Common"),
        CategorySymbol("PedalBike", "Pedal Bike", "Transport"),
        CategorySymbol("Pending", "Pending", "Other"),
        CategorySymbol("PendingActions", "Pending Actions", "Other"),
        CategorySymbol("Pentagon", "Pentagon", "Other"),
        CategorySymbol("People", "People", "People"),
        CategorySymbol("PeopleAlt", "People Alt", "People"),
        CategorySymbol("PeopleOutline", "People Outline", "People"),
        CategorySymbol("Percent", "Percent", "Finance"),
        CategorySymbol("PermCameraMic", "Perm Camera Mic", "Work & Devices"),
        CategorySymbol("PermContactCalendar", "Perm Contact Calendar", "Communication"),
        CategorySymbol("PermDataSetting", "Perm Data Setting", "Other"),
        CategorySymbol("PermDeviceInformation", "Perm Device Information", "Other"),
        CategorySymbol("PermIdentity", "Perm Identity", "Other"),
        CategorySymbol("PermMedia", "Perm Media", "Other"),
        CategorySymbol("PermPhoneMsg", "Perm Phone Msg", "Work & Devices"),
        CategorySymbol("PermScanWifi", "Perm Scan Wifi", "Communication"),
        CategorySymbol("Person", "Person", "Common"),
        CategorySymbol("Person2", "Person2", "Other"),
        CategorySymbol("Person3", "Person3", "Other"),
        CategorySymbol("Person4", "Person4", "Other"),
        CategorySymbol("PersonAdd", "Person Add", "People"),
        CategorySymbol("PersonAddAlt", "Person Add Alt", "People"),
        CategorySymbol("PersonAddAlt1", "Person Add Alt1", "People"),
        CategorySymbol("PersonAddDisabled", "Person Add Disabled", "People"),
        CategorySymbol("PersonOff", "Person Off", "People"),
        CategorySymbol("PersonOutline", "Person Outline", "People"),
        CategorySymbol("PersonPin", "Person Pin", "People"),
        CategorySymbol("PersonPinCircle", "Person Pin Circle", "People"),
        CategorySymbol("PersonRemove", "Person Remove", "People"),
        CategorySymbol("PersonRemoveAlt1", "Person Remove Alt1", "People"),
        CategorySymbol("PersonSearch", "Person Search", "People"),
        CategorySymbol("PersonalInjury", "Personal Injury", "Other"),
        CategorySymbol("PersonalVideo", "Personal Video", "Media & Art"),
        CategorySymbol("PestControl", "Pest Control", "Nature & Weather"),
        CategorySymbol("PestControlRodent", "Pest Control Rodent", "Nature & Weather"),
        CategorySymbol("Pets", "Pets", "Common"),
        CategorySymbol("Phishing", "Phishing", "Other"),
        CategorySymbol("Phone", "Phone", "Common"),
        CategorySymbol("PhoneAndroid", "Phone Android", "Work & Devices"),
        CategorySymbol("PhoneBluetoothSpeaker", "Phone Bluetooth Speaker", "Work & Devices"),
        CategorySymbol("PhoneCallback", "Phone Callback", "Work & Devices"),
        CategorySymbol("PhoneDisabled", "Phone Disabled", "Work & Devices"),
        CategorySymbol("PhoneEnabled", "Phone Enabled", "Work & Devices"),
        CategorySymbol("PhoneForwarded", "Phone Forwarded", "Work & Devices"),
        CategorySymbol("PhoneInTalk", "Phone In Talk", "Work & Devices"),
        CategorySymbol("PhoneIphone", "Phone Iphone", "Work & Devices"),
        CategorySymbol("PhoneLocked", "Phone Locked", "Work & Devices"),
        CategorySymbol("PhoneMissed", "Phone Missed", "Work & Devices"),
        CategorySymbol("PhonePaused", "Phone Paused", "Work & Devices"),
        CategorySymbol("Phonelink", "Phonelink", "Other"),
        CategorySymbol("PhonelinkErase", "Phonelink Erase", "Other"),
        CategorySymbol("PhonelinkLock", "Phonelink Lock", "Security"),
        CategorySymbol("PhonelinkOff", "Phonelink Off", "Other"),
        CategorySymbol("PhonelinkRing", "Phonelink Ring", "Other"),
        CategorySymbol("PhonelinkSetup", "Phonelink Setup", "Other"),
        CategorySymbol("Photo", "Photo", "Media & Art"),
        CategorySymbol("PhotoAlbum", "Photo Album", "Media & Art"),
        CategorySymbol("PhotoCamera", "Photo Camera", "Work & Devices"),
        CategorySymbol("PhotoCameraBack", "Photo Camera Back", "Work & Devices"),
        CategorySymbol("PhotoCameraFront", "Photo Camera Front", "Work & Devices"),
        CategorySymbol("PhotoFilter", "Photo Filter", "Media & Art"),
        CategorySymbol("PhotoLibrary", "Photo Library", "Media & Art"),
        CategorySymbol("PhotoSizeSelectActual", "Photo Size Select Actual", "Media & Art"),
        CategorySymbol("PhotoSizeSelectLarge", "Photo Size Select Large", "Media & Art"),
        CategorySymbol("PhotoSizeSelectSmall", "Photo Size Select Small", "Media & Art"),
        CategorySymbol("Php", "Php", "Other"),
        CategorySymbol("Piano", "Piano", "Other"),
        CategorySymbol("PianoOff", "Piano Off", "Other"),
        CategorySymbol("PictureAsPdf", "Picture As Pdf", "Other"),
        CategorySymbol("PictureInPicture", "Picture In Picture", "Other"),
        CategorySymbol("PictureInPictureAlt", "Picture In Picture Alt", "Other"),
        CategorySymbol("PieChart", "Pie Chart", "Finance"),
        CategorySymbol("PieChartOutline", "Pie Chart Outline", "Finance"),
        CategorySymbol("Pin", "Pin", "Other"),
        CategorySymbol("PinDrop", "Pin Drop", "Nature & Weather"),
        CategorySymbol("PinEnd", "Pin End", "Other"),
        CategorySymbol("PinInvoke", "Pin Invoke", "Other"),
        CategorySymbol("Pinch", "Pinch", "Other"),
        CategorySymbol("PivotTableChart", "Pivot Table Chart", "Finance"),
        CategorySymbol("Pix", "Pix", "Other"),
        CategorySymbol("Place", "Place", "Common"),
        CategorySymbol("Plagiarism", "Plagiarism", "Other"),
        CategorySymbol("PlayArrow", "Play Arrow", "Common"),
        CategorySymbol("PlayCircle", "Play Circle", "Media & Art"),
        CategorySymbol("PlayCircleFilled", "Play Circle Filled", "Media & Art"),
        CategorySymbol("PlayCircleOutline", "Play Circle Outline", "Media & Art"),
        CategorySymbol("PlayDisabled", "Play Disabled", "Media & Art"),
        CategorySymbol("PlayForWork", "Play For Work", "Work & Devices"),
        CategorySymbol("PlayLesson", "Play Lesson", "Media & Art"),
        CategorySymbol("PlaylistAdd", "Playlist Add", "Symbols"),
        CategorySymbol("PlaylistAddCheck", "Playlist Add Check", "Symbols"),
        CategorySymbol("PlaylistAddCheckCircle", "Playlist Add Check Circle", "Symbols"),
        CategorySymbol("PlaylistAddCircle", "Playlist Add Circle", "Symbols"),
        CategorySymbol("PlaylistPlay", "Playlist Play", "Media & Art"),
        CategorySymbol("PlaylistRemove", "Playlist Remove", "Symbols"),
        CategorySymbol("Plumbing", "Plumbing", "Tools"),
        CategorySymbol("PlusOne", "Plus One", "Other"),
        CategorySymbol("Podcasts", "Podcasts", "Other"),
        CategorySymbol("PointOfSale", "Point Of Sale", "Other"),
        CategorySymbol("Policy", "Policy", "Security"),
        CategorySymbol("Poll", "Poll", "Other"),
        CategorySymbol("Polyline", "Polyline", "Other"),
        CategorySymbol("Polymer", "Polymer", "Other"),
        CategorySymbol("Pool", "Pool", "Leisure"),
        CategorySymbol("PortableWifiOff", "Portable Wifi Off", "Communication"),
        CategorySymbol("Portrait", "Portrait", "Other"),
        CategorySymbol("PostAdd", "Post Add", "Symbols"),
        CategorySymbol("Power", "Power", "Other"),
        CategorySymbol("PowerInput", "Power Input", "Other"),
        CategorySymbol("PowerOff", "Power Off", "Other"),
        CategorySymbol("PowerSettingsNew", "Power Settings New", "Tools"),
        CategorySymbol("PrecisionManufacturing", "Precision Manufacturing", "Other"),
        CategorySymbol("PregnantWoman", "Pregnant Woman", "Health"),
        CategorySymbol("PresentToAll", "Present To All", "Other"),
        CategorySymbol("Preview", "Preview", "Other"),
        CategorySymbol("PriceChange", "Price Change", "Shopping"),
        CategorySymbol("PriceCheck", "Price Check", "Shopping"),
        CategorySymbol("Print", "Print", "Work & Devices"),
        CategorySymbol("PrintDisabled", "Print Disabled", "Work & Devices"),
        CategorySymbol("PriorityHigh", "Priority High", "Other"),
        CategorySymbol("PrivacyTip", "Privacy Tip", "Security"),
        CategorySymbol("PrivateConnectivity", "Private Connectivity", "Other"),
        CategorySymbol("ProductionQuantityLimits", "Production Quantity Limits", "Other"),
        CategorySymbol("Propane", "Propane", "Other"),
        CategorySymbol("PropaneTank", "Propane Tank", "Other"),
        CategorySymbol("Psychology", "Psychology", "Health"),
        CategorySymbol("PsychologyAlt", "Psychology Alt", "Health"),
        CategorySymbol("Public", "Public", "Travel"),
        CategorySymbol("PublicOff", "Public Off", "Travel"),
        CategorySymbol("Publish", "Publish", "Other"),
        CategorySymbol("PublishedWithChanges", "Published With Changes", "Other"),
        CategorySymbol("PunchClock", "Punch Clock", "Other"),
        CategorySymbol("PushPin", "Push Pin", "Other"),
        CategorySymbol("QrCode", "Qr Code", "Work & Devices"),
        CategorySymbol("QrCode2", "Qr Code2", "Other"),
        CategorySymbol("QrCodeScanner", "Qr Code Scanner", "Work & Devices"),
        CategorySymbol("QueryBuilder", "Query Builder", "Other"),
        CategorySymbol("QueryStats", "Query Stats", "Other"),
        CategorySymbol("QuestionAnswer", "Question Answer", "Communication"),
        CategorySymbol("QuestionMark", "Question Mark", "Communication"),
        CategorySymbol("Queue", "Queue", "Other"),
        CategorySymbol("QueueMusic", "Queue Music", "Leisure"),
        CategorySymbol("QueuePlayNext", "Queue Play Next", "Media & Art"),
        CategorySymbol("Quickreply", "Quickreply", "Other"),
        CategorySymbol("Quiz", "Quiz", "Other"),
        CategorySymbol("RMobiledata", "R Mobiledata", "Other"),
        CategorySymbol("Radar", "Radar", "Other"),
        CategorySymbol("Radio", "Radio", "Media & Art"),
        CategorySymbol("RadioButtonChecked", "Radio Button Checked", "Media & Art"),
        CategorySymbol("RadioButtonUnchecked", "Radio Button Unchecked", "Media & Art"),
        CategorySymbol("RailwayAlert", "Railway Alert", "Transport"),
        CategorySymbol("RamenDining", "Ramen Dining", "Food & Drink"),
        CategorySymbol("RampLeft", "Ramp Left", "Other"),
        CategorySymbol("RampRight", "Ramp Right", "Other"),
        CategorySymbol("RateReview", "Rate Review", "Other"),
        CategorySymbol("RawOff", "Raw Off", "Other"),
        CategorySymbol("RawOn", "Raw On", "Other"),
        CategorySymbol("ReadMore", "Read More", "Symbols"),
        CategorySymbol("RealEstateAgent", "Real Estate Agent", "Other"),
        CategorySymbol("Receipt", "Receipt", "Finance"),
        CategorySymbol("ReceiptLong", "Receipt Long", "Common"),
        CategorySymbol("RecentActors", "Recent Actors", "Other"),
        CategorySymbol("Recommend", "Recommend", "Other"),
        CategorySymbol("RecordVoiceOver", "Record Voice Over", "Other"),
        CategorySymbol("Rectangle", "Rectangle", "Other"),
        CategorySymbol("Recycling", "Recycling", "Nature & Weather"),
        CategorySymbol("Redeem", "Redeem", "Shopping"),
        CategorySymbol("Redo", "Redo", "Other"),
        CategorySymbol("ReduceCapacity", "Reduce Capacity", "Other"),
        CategorySymbol("Refresh", "Refresh", "Common"),
        CategorySymbol("RememberMe", "Remember Me", "Other"),
        CategorySymbol("Remove", "Remove", "Symbols"),
        CategorySymbol("RemoveCircle", "Remove Circle", "Symbols"),
        CategorySymbol("RemoveCircleOutline", "Remove Circle Outline", "Symbols"),
        CategorySymbol("RemoveDone", "Remove Done", "Symbols"),
        CategorySymbol("RemoveFromQueue", "Remove From Queue", "Symbols"),
        CategorySymbol("RemoveModerator", "Remove Moderator", "Symbols"),
        CategorySymbol("RemoveRedEye", "Remove Red Eye", "Symbols"),
        CategorySymbol("RemoveRoad", "Remove Road", "Symbols"),
        CategorySymbol("RemoveShoppingCart", "Remove Shopping Cart", "Shopping"),
        CategorySymbol("Reorder", "Reorder", "Other"),
        CategorySymbol("Repartition", "Repartition", "Other"),
        CategorySymbol("Repeat", "Repeat", "Other"),
        CategorySymbol("RepeatOn", "Repeat On", "Other"),
        CategorySymbol("RepeatOne", "Repeat One", "Other"),
        CategorySymbol("RepeatOneOn", "Repeat One On", "Other"),
        CategorySymbol("Replay", "Replay", "Other"),
        CategorySymbol("Replay10", "Replay10", "Other"),
        CategorySymbol("Replay30", "Replay30", "Other"),
        CategorySymbol("Replay5", "Replay5", "Other"),
        CategorySymbol("ReplayCircleFilled", "Replay Circle Filled", "Symbols"),
        CategorySymbol("Reply", "Reply", "Other"),
        CategorySymbol("ReplyAll", "Reply All", "Other"),
        CategorySymbol("Report", "Report", "Other"),
        CategorySymbol("ReportGmailerrorred", "Report Gmailerrorred", "Other"),
        CategorySymbol("ReportOff", "Report Off", "Other"),
        CategorySymbol("ReportProblem", "Report Problem", "Other"),
        CategorySymbol("RequestPage", "Request Page", "Finance"),
        CategorySymbol("RequestQuote", "Request Quote", "Finance"),
        CategorySymbol("ResetTv", "Reset Tv", "Media & Art"),
        CategorySymbol("RestartAlt", "Restart Alt", "Other"),
        CategorySymbol("Restaurant", "Restaurant", "Common"),
        CategorySymbol("RestaurantMenu", "Restaurant Menu", "Food & Drink"),
        CategorySymbol("Restore", "Restore", "Other"),
        CategorySymbol("RestoreFromTrash", "Restore From Trash", "Other"),
        CategorySymbol("RestorePage", "Restore Page", "Other"),
        CategorySymbol("Reviews", "Reviews", "Other"),
        CategorySymbol("RiceBowl", "Rice Bowl", "Food & Drink"),
        CategorySymbol("RingVolume", "Ring Volume", "Media & Art"),
        CategorySymbol("Rocket", "Rocket", "Other"),
        CategorySymbol("RocketLaunch", "Rocket Launch", "Other"),
        CategorySymbol("RollerShades", "Roller Shades", "Other"),
        CategorySymbol("RollerShadesClosed", "Roller Shades Closed", "Other"),
        CategorySymbol("RollerSkating", "Roller Skating", "Other"),
        CategorySymbol("Roofing", "Roofing", "Other"),
        CategorySymbol("Room", "Room", "Other"),
        CategorySymbol("RoomPreferences", "Room Preferences", "Other"),
        CategorySymbol("RoomService", "Room Service", "Other"),
        CategorySymbol("Rotate90DegreesCcw", "Rotate90 Degrees Ccw", "Other"),
        CategorySymbol("Rotate90DegreesCw", "Rotate90 Degrees Cw", "Other"),
        CategorySymbol("RotateLeft", "Rotate Left", "Other"),
        CategorySymbol("RotateRight", "Rotate Right", "Other"),
        CategorySymbol("RoundaboutLeft", "Roundabout Left", "Other"),
        CategorySymbol("RoundaboutRight", "Roundabout Right", "Other"),
        CategorySymbol("RoundedCorner", "Rounded Corner", "Other"),
        CategorySymbol("Route", "Route", "Other"),
        CategorySymbol("Router", "Router", "Other"),
        CategorySymbol("Rowing", "Rowing", "Other"),
        CategorySymbol("RssFeed", "Rss Feed", "Communication"),
        CategorySymbol("Rsvp", "Rsvp", "Other"),
        CategorySymbol("Rtt", "Rtt", "Other"),
        CategorySymbol("Rule", "Rule", "Other"),
        CategorySymbol("RuleFolder", "Rule Folder", "Other"),
        CategorySymbol("RunCircle", "Run Circle", "Symbols"),
        CategorySymbol("RunningWithErrors", "Running With Errors", "Other"),
        CategorySymbol("RvHookup", "Rv Hookup", "Other"),
        CategorySymbol("SafetyCheck", "Safety Check", "Symbols"),
        CategorySymbol("SafetyDivider", "Safety Divider", "Other"),
        CategorySymbol("Sailing", "Sailing", "Transport"),
        CategorySymbol("Sanitizer", "Sanitizer", "Health"),
        CategorySymbol("Satellite", "Satellite", "Other"),
        CategorySymbol("SatelliteAlt", "Satellite Alt", "Other"),
        CategorySymbol("Save", "Save", "Other"),
        CategorySymbol("SaveAlt", "Save Alt", "Other"),
        CategorySymbol("SaveAs", "Save As", "Other"),
        CategorySymbol("SavedSearch", "Saved Search", "Symbols"),
        CategorySymbol("Savings", "Savings", "Common"),
        CategorySymbol("Scale", "Scale", "Other"),
        CategorySymbol("Scanner", "Scanner", "Other"),
        CategorySymbol("ScatterPlot", "Scatter Plot", "Other"),
        CategorySymbol("Schedule", "Schedule", "Other"),
        CategorySymbol("ScheduleSend", "Schedule Send", "Communication"),
        CategorySymbol("Schema", "Schema", "Other"),
        CategorySymbol("School", "School", "Work & Devices"),
        CategorySymbol("Science", "Science", "Work & Devices"),
        CategorySymbol("Score", "Score", "Other"),
        CategorySymbol("Scoreboard", "Scoreboard", "Other"),
        CategorySymbol("ScreenLockLandscape", "Screen Lock Landscape", "Nature & Weather"),
        CategorySymbol("ScreenLockPortrait", "Screen Lock Portrait", "Security"),
        CategorySymbol("ScreenLockRotation", "Screen Lock Rotation", "Security"),
        CategorySymbol("ScreenRotation", "Screen Rotation", "Other"),
        CategorySymbol("ScreenRotationAlt", "Screen Rotation Alt", "Other"),
        CategorySymbol("ScreenSearchDesktop", "Screen Search Desktop", "Symbols"),
        CategorySymbol("ScreenShare", "Screen Share", "Symbols"),
        CategorySymbol("Screenshot", "Screenshot", "Other"),
        CategorySymbol("ScreenshotMonitor", "Screenshot Monitor", "Health"),
        CategorySymbol("ScubaDiving", "Scuba Diving", "Other"),
        CategorySymbol("Sd", "Sd", "Other"),
        CategorySymbol("SdCard", "Sd Card", "Finance"),
        CategorySymbol("SdCardAlert", "Sd Card Alert", "Finance"),
        CategorySymbol("SdStorage", "Sd Storage", "Work & Devices"),
        CategorySymbol("Search", "Search", "Common"),
        CategorySymbol("SearchOff", "Search Off", "Symbols"),
        CategorySymbol("Security", "Security", "Security"),
        CategorySymbol("SecurityUpdate", "Security Update", "Security"),
        CategorySymbol("SecurityUpdateGood", "Security Update Good", "Security"),
        CategorySymbol("SecurityUpdateWarning", "Security Update Warning", "Security"),
        CategorySymbol("Segment", "Segment", "Other"),
        CategorySymbol("SelectAll", "Select All", "Other"),
        CategorySymbol("SelfImprovement", "Self Improvement", "Health"),
        CategorySymbol("Sell", "Sell", "Shopping"),
        CategorySymbol("Send", "Send", "Communication"),
        CategorySymbol("SendAndArchive", "Send And Archive", "Communication"),
        CategorySymbol("SendTimeExtension", "Send Time Extension", "Communication"),
        CategorySymbol("SendToMobile", "Send To Mobile", "Communication"),
        CategorySymbol("SensorDoor", "Sensor Door", "Home"),
        CategorySymbol("SensorOccupied", "Sensor Occupied", "Other"),
        CategorySymbol("SensorWindow", "Sensor Window", "Home"),
        CategorySymbol("Sensors", "Sensors", "Other"),
        CategorySymbol("SensorsOff", "Sensors Off", "Other"),
        CategorySymbol("SentimentDissatisfied", "Sentiment Dissatisfied", "People"),
        CategorySymbol("SentimentNeutral", "Sentiment Neutral", "People"),
        CategorySymbol("SentimentSatisfied", "Sentiment Satisfied", "People"),
        CategorySymbol("SentimentSatisfiedAlt", "Sentiment Satisfied Alt", "People"),
        CategorySymbol("SentimentVeryDissatisfied", "Sentiment Very Dissatisfied", "People"),
        CategorySymbol("SentimentVerySatisfied", "Sentiment Very Satisfied", "People"),
        CategorySymbol("SetMeal", "Set Meal", "Food & Drink"),
        CategorySymbol("Settings", "Settings", "Common"),
        CategorySymbol("SettingsAccessibility", "Settings Accessibility", "People"),
        CategorySymbol("SettingsApplications", "Settings Applications", "Tools"),
        CategorySymbol("SettingsBackupRestore", "Settings Backup Restore", "Tools"),
        CategorySymbol("SettingsBluetooth", "Settings Bluetooth", "Tools"),
        CategorySymbol("SettingsBrightness", "Settings Brightness", "Tools"),
        CategorySymbol("SettingsCell", "Settings Cell", "Tools"),
        CategorySymbol("SettingsEthernet", "Settings Ethernet", "Tools"),
        CategorySymbol("SettingsInputAntenna", "Settings Input Antenna", "Tools"),
        CategorySymbol("SettingsInputComponent", "Settings Input Component", "Tools"),
        CategorySymbol("SettingsInputComposite", "Settings Input Composite", "Tools"),
        CategorySymbol("SettingsInputHdmi", "Settings Input Hdmi", "Tools"),
        CategorySymbol("SettingsInputSvideo", "Settings Input Svideo", "Tools"),
        CategorySymbol("SettingsOverscan", "Settings Overscan", "Tools"),
        CategorySymbol("SettingsPhone", "Settings Phone", "Work & Devices"),
        CategorySymbol("SettingsPower", "Settings Power", "Tools"),
        CategorySymbol("SettingsRemote", "Settings Remote", "Tools"),
        CategorySymbol("SettingsSuggest", "Settings Suggest", "Tools"),
        CategorySymbol("SettingsSystemDaydream", "Settings System Daydream", "Tools"),
        CategorySymbol("SettingsVoice", "Settings Voice", "Tools"),
        CategorySymbol("SevereCold", "Severe Cold", "Other"),
        CategorySymbol("ShapeLine", "Shape Line", "Other"),
        CategorySymbol("Share", "Share", "Common"),
        CategorySymbol("ShareLocation", "Share Location", "Symbols"),
        CategorySymbol("Shield", "Shield", "Security"),
        CategorySymbol("ShieldMoon", "Shield Moon", "Nature & Weather"),
        CategorySymbol("Shop", "Shop", "Shopping"),
        CategorySymbol("Shop2", "Shop2", "Other"),
        CategorySymbol("ShopTwo", "Shop Two", "Shopping"),
        CategorySymbol("ShoppingBag", "Shopping Bag", "Common"),
        CategorySymbol("ShoppingBasket", "Shopping Basket", "Shopping"),
        CategorySymbol("ShoppingCart", "Shopping Cart", "Common"),
        CategorySymbol("ShoppingCartCheckout", "Shopping Cart Checkout", "Shopping"),
        CategorySymbol("ShortText", "Short Text", "Media & Art"),
        CategorySymbol("Shortcut", "Shortcut", "Other"),
        CategorySymbol("ShowChart", "Show Chart", "Finance"),
        CategorySymbol("Shower", "Shower", "Home"),
        CategorySymbol("Shuffle", "Shuffle", "Other"),
        CategorySymbol("ShuffleOn", "Shuffle On", "Other"),
        CategorySymbol("ShutterSpeed", "Shutter Speed", "Other"),
        CategorySymbol("Sick", "Sick", "Health"),
        CategorySymbol("SignLanguage", "Sign Language", "Other"),
        CategorySymbol("SignalCellular0Bar", "Signal Cellular0 Bar", "Food & Drink"),
        CategorySymbol("SignalCellular4Bar", "Signal Cellular4 Bar", "Food & Drink"),
        CategorySymbol("SignalCellularAlt", "Signal Cellular Alt", "Communication"),
        CategorySymbol("SignalCellularAlt1Bar", "Signal Cellular Alt1 Bar", "Food & Drink"),
        CategorySymbol("SignalCellularAlt2Bar", "Signal Cellular Alt2 Bar", "Food & Drink"),
        CategorySymbol("SignalCellularConnectedNoInternet0Bar", "Signal Cellular Connected No Internet0 Bar", "Food & Drink"),
        CategorySymbol("SignalCellularConnectedNoInternet4Bar", "Signal Cellular Connected No Internet4 Bar", "Food & Drink"),
        CategorySymbol("SignalCellularNoSim", "Signal Cellular No Sim", "Communication"),
        CategorySymbol("SignalCellularNodata", "Signal Cellular Nodata", "Communication"),
        CategorySymbol("SignalCellularNull", "Signal Cellular Null", "Communication"),
        CategorySymbol("SignalCellularOff", "Signal Cellular Off", "Communication"),
        CategorySymbol("SignalWifi0Bar", "Signal Wifi0 Bar", "Food & Drink"),
        CategorySymbol("SignalWifi4Bar", "Signal Wifi4 Bar", "Food & Drink"),
        CategorySymbol("SignalWifi4BarLock", "Signal Wifi4 Bar Lock", "Food & Drink"),
        CategorySymbol("SignalWifiBad", "Signal Wifi Bad", "Communication"),
        CategorySymbol("SignalWifiConnectedNoInternet4", "Signal Wifi Connected No Internet4", "Communication"),
        CategorySymbol("SignalWifiOff", "Signal Wifi Off", "Communication"),
        CategorySymbol("SignalWifiStatusbar4Bar", "Signal Wifi Statusbar4 Bar", "Food & Drink"),
        CategorySymbol("SignalWifiStatusbarConnectedNoInternet4", "Signal Wifi Statusbar Connected No Internet4", "Communication"),
        CategorySymbol("SignalWifiStatusbarNull", "Signal Wifi Statusbar Null", "Communication"),
        CategorySymbol("Signpost", "Signpost", "Other"),
        CategorySymbol("SimCard", "Sim Card", "Finance"),
        CategorySymbol("SimCardAlert", "Sim Card Alert", "Finance"),
        CategorySymbol("SimCardDownload", "Sim Card Download", "Finance"),
        CategorySymbol("SingleBed", "Single Bed", "Home"),
        CategorySymbol("Sip", "Sip", "Other"),
        CategorySymbol("Skateboarding", "Skateboarding", "Leisure"),
        CategorySymbol("SkipNext", "Skip Next", "Media & Art"),
        CategorySymbol("SkipPrevious", "Skip Previous", "Media & Art"),
        CategorySymbol("Sledding", "Sledding", "Other"),
        CategorySymbol("Slideshow", "Slideshow", "Other"),
        CategorySymbol("SlowMotionVideo", "Slow Motion Video", "Media & Art"),
        CategorySymbol("SmartButton", "Smart Button", "Other"),
        CategorySymbol("SmartDisplay", "Smart Display", "Other"),
        CategorySymbol("SmartScreen", "Smart Screen", "Other"),
        CategorySymbol("SmartToy", "Smart Toy", "Other"),
        CategorySymbol("Smartphone", "Smartphone", "Common"),
        CategorySymbol("SmokeFree", "Smoke Free", "Other"),
        CategorySymbol("SmokingRooms", "Smoking Rooms", "Other"),
        CategorySymbol("Sms", "Sms", "Other"),
        CategorySymbol("SmsFailed", "Sms Failed", "Other"),
        CategorySymbol("SnippetFolder", "Snippet Folder", "Other"),
        CategorySymbol("Snooze", "Snooze", "Other"),
        CategorySymbol("Snowboarding", "Snowboarding", "Other"),
        CategorySymbol("Snowmobile", "Snowmobile", "Other"),
        CategorySymbol("Snowshoeing", "Snowshoeing", "Other"),
        CategorySymbol("Soap", "Soap", "Other"),
        CategorySymbol("SocialDistance", "Social Distance", "Other"),
        CategorySymbol("SolarPower", "Solar Power", "Nature & Weather"),
        CategorySymbol("Sort", "Sort", "Other"),
        CategorySymbol("SortByAlpha", "Sort By Alpha", "Other"),
        CategorySymbol("Sos", "Sos", "Other"),
        CategorySymbol("SoupKitchen", "Soup Kitchen", "Food & Drink"),
        CategorySymbol("Source", "Source", "Other"),
        CategorySymbol("South", "South", "Other"),
        CategorySymbol("SouthAmerica", "South America", "Other"),
        CategorySymbol("SouthEast", "South East", "Other"),
        CategorySymbol("SouthWest", "South West", "Other"),
        CategorySymbol("Spa", "Spa", "Health"),
        CategorySymbol("SpaceBar", "Space Bar", "Food & Drink"),
        CategorySymbol("SpaceDashboard", "Space Dashboard", "Other"),
        CategorySymbol("SpatialAudio", "Spatial Audio", "Other"),
        CategorySymbol("SpatialAudioOff", "Spatial Audio Off", "Other"),
        CategorySymbol("SpatialTracking", "Spatial Tracking", "Other"),
        CategorySymbol("Speaker", "Speaker", "Media & Art"),
        CategorySymbol("SpeakerGroup", "Speaker Group", "People"),
        CategorySymbol("SpeakerNotes", "Speaker Notes", "Media & Art"),
        CategorySymbol("SpeakerNotesOff", "Speaker Notes Off", "Media & Art"),
        CategorySymbol("SpeakerPhone", "Speaker Phone", "Work & Devices"),
        CategorySymbol("Speed", "Speed", "Other"),
        CategorySymbol("Spellcheck", "Spellcheck", "Other"),
        CategorySymbol("Splitscreen", "Splitscreen", "Other"),
        CategorySymbol("Spoke", "Spoke", "Other"),
        CategorySymbol("Sports", "Sports", "Leisure"),
        CategorySymbol("SportsBar", "Sports Bar", "Food & Drink"),
        CategorySymbol("SportsBaseball", "Sports Baseball", "Leisure"),
        CategorySymbol("SportsBasketball", "Sports Basketball", "Leisure"),
        CategorySymbol("SportsCricket", "Sports Cricket", "Leisure"),
        CategorySymbol("SportsEsports", "Sports Esports", "Common"),
        CategorySymbol("SportsFootball", "Sports Football", "Leisure"),
        CategorySymbol("SportsGolf", "Sports Golf", "Leisure"),
        CategorySymbol("SportsGymnastics", "Sports Gymnastics", "Leisure"),
        CategorySymbol("SportsHandball", "Sports Handball", "Leisure"),
        CategorySymbol("SportsHockey", "Sports Hockey", "Leisure"),
        CategorySymbol("SportsKabaddi", "Sports Kabaddi", "Leisure"),
        CategorySymbol("SportsMartialArts", "Sports Martial Arts", "Leisure"),
        CategorySymbol("SportsMma", "Sports Mma", "Leisure"),
        CategorySymbol("SportsMotorsports", "Sports Motorsports", "Leisure"),
        CategorySymbol("SportsRugby", "Sports Rugby", "Leisure"),
        CategorySymbol("SportsScore", "Sports Score", "Leisure"),
        CategorySymbol("SportsSoccer", "Sports Soccer", "Leisure"),
        CategorySymbol("SportsTennis", "Sports Tennis", "Leisure"),
        CategorySymbol("SportsVolleyball", "Sports Volleyball", "Leisure"),
        CategorySymbol("Square", "Square", "Symbols"),
        CategorySymbol("SquareFoot", "Square Foot", "Symbols"),
        CategorySymbol("SsidChart", "Ssid Chart", "Finance"),
        CategorySymbol("StackedBarChart", "Stacked Bar Chart", "Food & Drink"),
        CategorySymbol("StackedLineChart", "Stacked Line Chart", "Finance"),
        CategorySymbol("Stadium", "Stadium", "Other"),
        CategorySymbol("Stairs", "Stairs", "Other"),
        CategorySymbol("Star", "Star", "Common"),
        CategorySymbol("StarBorder", "Star Border", "Symbols"),
        CategorySymbol("StarBorderPurple500", "Star Border Purple500", "Symbols"),
        CategorySymbol("StarHalf", "Star Half", "Symbols"),
        CategorySymbol("StarOutline", "Star Outline", "Symbols"),
        CategorySymbol("StarPurple500", "Star Purple500", "Symbols"),
        CategorySymbol("StarRate", "Star Rate", "Symbols"),
        CategorySymbol("Stars", "Stars", "Other"),
        CategorySymbol("Start", "Start", "Other"),
        CategorySymbol("StayCurrentLandscape", "Stay Current Landscape", "Nature & Weather"),
        CategorySymbol("StayCurrentPortrait", "Stay Current Portrait", "Other"),
        CategorySymbol("StayPrimaryLandscape", "Stay Primary Landscape", "Nature & Weather"),
        CategorySymbol("StayPrimaryPortrait", "Stay Primary Portrait", "Other"),
        CategorySymbol("StickyNote2", "Sticky Note2", "Other"),
        CategorySymbol("Stop", "Stop", "Other"),
        CategorySymbol("StopCircle", "Stop Circle", "Symbols"),
        CategorySymbol("StopScreenShare", "Stop Screen Share", "Symbols"),
        CategorySymbol("Storage", "Storage", "Work & Devices"),
        CategorySymbol("Store", "Store", "Shopping"),
        CategorySymbol("StoreMallDirectory", "Store Mall Directory", "Shopping"),
        CategorySymbol("Storefront", "Storefront", "Shopping"),
        CategorySymbol("Storm", "Storm", "Nature & Weather"),
        CategorySymbol("Straight", "Straight", "Other"),
        CategorySymbol("Straighten", "Straighten", "Tools"),
        CategorySymbol("Stream", "Stream", "Other"),
        CategorySymbol("Streetview", "Streetview", "Other"),
        CategorySymbol("StrikethroughS", "Strikethrough S", "Other"),
        CategorySymbol("Stroller", "Stroller", "Other"),
        CategorySymbol("Style", "Style", "Other"),
        CategorySymbol("SubdirectoryArrowLeft", "Subdirectory Arrow Left", "Symbols"),
        CategorySymbol("SubdirectoryArrowRight", "Subdirectory Arrow Right", "Symbols"),
        CategorySymbol("Subject", "Subject", "Other"),
        CategorySymbol("Subscript", "Subscript", "Other"),
        CategorySymbol("Subscriptions", "Subscriptions", "Other"),
        CategorySymbol("Subtitles", "Subtitles", "Other"),
        CategorySymbol("SubtitlesOff", "Subtitles Off", "Other"),
        CategorySymbol("Subway", "Subway", "Transport"),
        CategorySymbol("Summarize", "Summarize", "Other"),
        CategorySymbol("Superscript", "Superscript", "Other"),
        CategorySymbol("SupervisedUserCircle", "Supervised User Circle", "Symbols"),
        CategorySymbol("SupervisorAccount", "Supervisor Account", "Finance"),
        CategorySymbol("Support", "Support", "People"),
        CategorySymbol("SupportAgent", "Support Agent", "People"),
        CategorySymbol("Surfing", "Surfing", "Other"),
        CategorySymbol("SurroundSound", "Surround Sound", "Other"),
        CategorySymbol("SwapCalls", "Swap Calls", "Other"),
        CategorySymbol("SwapHoriz", "Swap Horiz", "Other"),
        CategorySymbol("SwapHorizontalCircle", "Swap Horizontal Circle", "Symbols"),
        CategorySymbol("SwapVert", "Swap Vert", "Other"),
        CategorySymbol("SwapVerticalCircle", "Swap Vertical Circle", "Symbols"),
        CategorySymbol("Swipe", "Swipe", "Other"),
        CategorySymbol("SwipeDown", "Swipe Down", "Other"),
        CategorySymbol("SwipeDownAlt", "Swipe Down Alt", "Other"),
        CategorySymbol("SwipeLeft", "Swipe Left", "Other"),
        CategorySymbol("SwipeLeftAlt", "Swipe Left Alt", "Other"),
        CategorySymbol("SwipeRight", "Swipe Right", "Other"),
        CategorySymbol("SwipeRightAlt", "Swipe Right Alt", "Other"),
        CategorySymbol("SwipeUp", "Swipe Up", "Other"),
        CategorySymbol("SwipeUpAlt", "Swipe Up Alt", "Other"),
        CategorySymbol("SwipeVertical", "Swipe Vertical", "Other"),
        CategorySymbol("SwitchAccessShortcut", "Switch Access Shortcut", "Other"),
        CategorySymbol("SwitchAccessShortcutAdd", "Switch Access Shortcut Add", "Symbols"),
        CategorySymbol("SwitchAccount", "Switch Account", "Finance"),
        CategorySymbol("SwitchCamera", "Switch Camera", "Work & Devices"),
        CategorySymbol("SwitchLeft", "Switch Left", "Other"),
        CategorySymbol("SwitchRight", "Switch Right", "Other"),
        CategorySymbol("SwitchVideo", "Switch Video", "Media & Art"),
        CategorySymbol("Synagogue", "Synagogue", "Other"),
        CategorySymbol("Sync", "Sync", "Symbols"),
        CategorySymbol("SyncAlt", "Sync Alt", "Symbols"),
        CategorySymbol("SyncDisabled", "Sync Disabled", "Symbols"),
        CategorySymbol("SyncLock", "Sync Lock", "Security"),
        CategorySymbol("SyncProblem", "Sync Problem", "Symbols"),
        CategorySymbol("SystemSecurityUpdate", "System Security Update", "Security"),
        CategorySymbol("SystemSecurityUpdateGood", "System Security Update Good", "Security"),
        CategorySymbol("SystemSecurityUpdateWarning", "System Security Update Warning", "Security"),
        CategorySymbol("SystemUpdate", "System Update", "Other"),
        CategorySymbol("SystemUpdateAlt", "System Update Alt", "Other"),
        CategorySymbol("Tab", "Tab", "Other"),
        CategorySymbol("TabUnselected", "Tab Unselected", "Other"),
        CategorySymbol("TableBar", "Table Bar", "Food & Drink"),
        CategorySymbol("TableChart", "Table Chart", "Finance"),
        CategorySymbol("TableRestaurant", "Table Restaurant", "Food & Drink"),
        CategorySymbol("TableRows", "Table Rows", "Other"),
        CategorySymbol("TableView", "Table View", "Other"),
        CategorySymbol("Tablet", "Tablet", "Other"),
        CategorySymbol("TabletAndroid", "Tablet Android", "Other"),
        CategorySymbol("TabletMac", "Tablet Mac", "Other"),
        CategorySymbol("Tag", "Tag", "Other"),
        CategorySymbol("TagFaces", "Tag Faces", "Other"),
        CategorySymbol("TakeoutDining", "Takeout Dining", "Food & Drink"),
        CategorySymbol("TapAndPlay", "Tap And Play", "Media & Art"),
        CategorySymbol("Tapas", "Tapas", "Food & Drink"),
        CategorySymbol("Task", "Task", "Other"),
        CategorySymbol("TaskAlt", "Task Alt", "Other"),
        CategorySymbol("TaxiAlert", "Taxi Alert", "Transport"),
        CategorySymbol("TempleBuddhist", "Temple Buddhist", "Other"),
        CategorySymbol("TempleHindu", "Temple Hindu", "Other"),
        CategorySymbol("Terminal", "Terminal", "Work & Devices"),
        CategorySymbol("Terrain", "Terrain", "Other"),
        CategorySymbol("TextDecrease", "Text Decrease", "Media & Art"),
        CategorySymbol("TextFields", "Text Fields", "Media & Art"),
        CategorySymbol("TextFormat", "Text Format", "Media & Art"),
        CategorySymbol("TextIncrease", "Text Increase", "Media & Art"),
        CategorySymbol("TextRotateUp", "Text Rotate Up", "Media & Art"),
        CategorySymbol("TextRotateVertical", "Text Rotate Vertical", "Media & Art"),
        CategorySymbol("TextRotationAngledown", "Text Rotation Angledown", "Media & Art"),
        CategorySymbol("TextRotationAngleup", "Text Rotation Angleup", "Media & Art"),
        CategorySymbol("TextRotationDown", "Text Rotation Down", "Media & Art"),
        CategorySymbol("TextRotationNone", "Text Rotation None", "Media & Art"),
        CategorySymbol("TextSnippet", "Text Snippet", "Media & Art"),
        CategorySymbol("Textsms", "Textsms", "Other"),
        CategorySymbol("Texture", "Texture", "Other"),
        CategorySymbol("TheaterComedy", "Theater Comedy", "Leisure"),
        CategorySymbol("Theaters", "Theaters", "Other"),
        CategorySymbol("Thermostat", "Thermostat", "Other"),
        CategorySymbol("ThermostatAuto", "Thermostat Auto", "Tools"),
        CategorySymbol("ThumbDown", "Thumb Down", "Other"),
        CategorySymbol("ThumbDownAlt", "Thumb Down Alt", "Other"),
        CategorySymbol("ThumbDownOffAlt", "Thumb Down Off Alt", "Other"),
        CategorySymbol("ThumbUp", "Thumb Up", "Common"),
        CategorySymbol("ThumbUpAlt", "Thumb Up Alt", "Other"),
        CategorySymbol("ThumbUpOffAlt", "Thumb Up Off Alt", "Other"),
        CategorySymbol("ThumbsUpDown", "Thumbs Up Down", "Other"),
        CategorySymbol("Thunderstorm", "Thunderstorm", "Nature & Weather"),
        CategorySymbol("TimeToLeave", "Time To Leave", "Other"),
        CategorySymbol("Timelapse", "Timelapse", "Other"),
        CategorySymbol("Timeline", "Timeline", "Other"),
        CategorySymbol("Timer", "Timer", "Other"),
        CategorySymbol("Timer10", "Timer10", "Other"),
        CategorySymbol("Timer10Select", "Timer10 Select", "Other"),
        CategorySymbol("Timer3", "Timer3", "Other"),
        CategorySymbol("Timer3Select", "Timer3 Select", "Other"),
        CategorySymbol("TimerOff", "Timer Off", "Other"),
        CategorySymbol("TipsAndUpdates", "Tips And Updates", "Other"),
        CategorySymbol("TireRepair", "Tire Repair", "Other"),
        CategorySymbol("Title", "Title", "Other"),
        CategorySymbol("Toc", "Toc", "Other"),
        CategorySymbol("Today", "Today", "Other"),
        CategorySymbol("ToggleOff", "Toggle Off", "Symbols"),
        CategorySymbol("ToggleOn", "Toggle On", "Symbols"),
        CategorySymbol("Token", "Token", "Other"),
        CategorySymbol("Toll", "Toll", "Other"),
        CategorySymbol("Tonality", "Tonality", "Other"),
        CategorySymbol("Topic", "Topic", "Other"),
        CategorySymbol("Tornado", "Tornado", "Other"),
        CategorySymbol("TouchApp", "Touch App", "Other"),
        CategorySymbol("Tour", "Tour", "Travel"),
        CategorySymbol("Toys", "Toys", "Leisure"),
        CategorySymbol("TrackChanges", "Track Changes", "Other"),
        CategorySymbol("Traffic", "Traffic", "Transport"),
        CategorySymbol("Train", "Train", "Common"),
        CategorySymbol("Tram", "Tram", "Transport"),
        CategorySymbol("Transcribe", "Transcribe", "Other"),
        CategorySymbol("TransferWithinAStation", "Transfer Within A Station", "Transport"),
        CategorySymbol("Transform", "Transform", "Other"),
        CategorySymbol("Transgender", "Transgender", "Other"),
        CategorySymbol("TransitEnterexit", "Transit Enterexit", "Transport"),
        CategorySymbol("Translate", "Translate", "Other"),
        CategorySymbol("TravelExplore", "Travel Explore", "Travel"),
        CategorySymbol("TrendingDown", "Trending Down", "Finance"),
        CategorySymbol("TrendingFlat", "Trending Flat", "Finance"),
        CategorySymbol("TrendingUp", "Trending Up", "Common"),
        CategorySymbol("TripOrigin", "Trip Origin", "Other"),
        CategorySymbol("Troubleshoot", "Troubleshoot", "Other"),
        CategorySymbol("Try", "Try", "Other"),
        CategorySymbol("Tsunami", "Tsunami", "Other"),
        CategorySymbol("Tty", "Tty", "Other"),
        CategorySymbol("Tune", "Tune", "Tools"),
        CategorySymbol("Tungsten", "Tungsten", "Other"),
        CategorySymbol("TurnLeft", "Turn Left", "Other"),
        CategorySymbol("TurnRight", "Turn Right", "Other"),
        CategorySymbol("TurnSharpLeft", "Turn Sharp Left", "Other"),
        CategorySymbol("TurnSharpRight", "Turn Sharp Right", "Other"),
        CategorySymbol("TurnSlightLeft", "Turn Slight Left", "Other"),
        CategorySymbol("TurnSlightRight", "Turn Slight Right", "Other"),
        CategorySymbol("TurnedIn", "Turned In", "Other"),
        CategorySymbol("TurnedInNot", "Turned In Not", "Other"),
        CategorySymbol("Tv", "Tv", "Media & Art"),
        CategorySymbol("TvOff", "Tv Off", "Media & Art"),
        CategorySymbol("TwoWheeler", "Two Wheeler", "Other"),
        CategorySymbol("TypeSpecimen", "Type Specimen", "Other"),
        CategorySymbol("UTurnLeft", "U Turn Left", "Other"),
        CategorySymbol("UTurnRight", "U Turn Right", "Other"),
        CategorySymbol("Umbrella", "Umbrella", "Other"),
        CategorySymbol("Unarchive", "Unarchive", "Other"),
        CategorySymbol("Undo", "Undo", "Other"),
        CategorySymbol("UnfoldLess", "Unfold Less", "Other"),
        CategorySymbol("UnfoldLessDouble", "Unfold Less Double", "Other"),
        CategorySymbol("UnfoldMore", "Unfold More", "Symbols"),
        CategorySymbol("UnfoldMoreDouble", "Unfold More Double", "Symbols"),
        CategorySymbol("Unpublished", "Unpublished", "Other"),
        CategorySymbol("Unsubscribe", "Unsubscribe", "Other"),
        CategorySymbol("Upcoming", "Upcoming", "Other"),
        CategorySymbol("Update", "Update", "Other"),
        CategorySymbol("UpdateDisabled", "Update Disabled", "Other"),
        CategorySymbol("Upgrade", "Upgrade", "Other"),
        CategorySymbol("Upload", "Upload", "Common"),
        CategorySymbol("UploadFile", "Upload File", "Symbols"),
        CategorySymbol("Usb", "Usb", "Other"),
        CategorySymbol("UsbOff", "Usb Off", "Other"),
        CategorySymbol("Vaccines", "Vaccines", "Other"),
        CategorySymbol("VapeFree", "Vape Free", "Other"),
        CategorySymbol("VapingRooms", "Vaping Rooms", "Other"),
        CategorySymbol("Verified", "Verified", "Security"),
        CategorySymbol("VerifiedUser", "Verified User", "Security"),
        CategorySymbol("VerticalAlignBottom", "Vertical Align Bottom", "Other"),
        CategorySymbol("VerticalAlignCenter", "Vertical Align Center", "Other"),
        CategorySymbol("VerticalAlignTop", "Vertical Align Top", "Other"),
        CategorySymbol("VerticalDistribute", "Vertical Distribute", "Other"),
        CategorySymbol("VerticalShades", "Vertical Shades", "Other"),
        CategorySymbol("VerticalShadesClosed", "Vertical Shades Closed", "Other"),
        CategorySymbol("VerticalSplit", "Vertical Split", "Other"),
        CategorySymbol("Vibration", "Vibration", "Other"),
        CategorySymbol("VideoCall", "Video Call", "Communication"),
        CategorySymbol("VideoCameraBack", "Video Camera Back", "Work & Devices"),
        CategorySymbol("VideoCameraFront", "Video Camera Front", "Work & Devices"),
        CategorySymbol("VideoChat", "Video Chat", "Communication"),
        CategorySymbol("VideoFile", "Video File", "Media & Art"),
        CategorySymbol("VideoLabel", "Video Label", "Media & Art"),
        CategorySymbol("VideoLibrary", "Video Library", "Media & Art"),
        CategorySymbol("VideoSettings", "Video Settings", "Media & Art"),
        CategorySymbol("VideoStable", "Video Stable", "Media & Art"),
        CategorySymbol("Videocam", "Videocam", "Other"),
        CategorySymbol("VideocamOff", "Videocam Off", "Other"),
        CategorySymbol("VideogameAsset", "Videogame Asset", "Other"),
        CategorySymbol("VideogameAssetOff", "Videogame Asset Off", "Other"),
        CategorySymbol("ViewAgenda", "View Agenda", "Other"),
        CategorySymbol("ViewArray", "View Array", "Other"),
        CategorySymbol("ViewCarousel", "View Carousel", "Other"),
        CategorySymbol("ViewColumn", "View Column", "Other"),
        CategorySymbol("ViewComfy", "View Comfy", "Other"),
        CategorySymbol("ViewComfyAlt", "View Comfy Alt", "Other"),
        CategorySymbol("ViewCompact", "View Compact", "Other"),
        CategorySymbol("ViewCompactAlt", "View Compact Alt", "Other"),
        CategorySymbol("ViewCozy", "View Cozy", "Other"),
        CategorySymbol("ViewDay", "View Day", "Other"),
        CategorySymbol("ViewHeadline", "View Headline", "Other"),
        CategorySymbol("ViewInAr", "View In Ar", "Other"),
        CategorySymbol("ViewKanban", "View Kanban", "Other"),
        CategorySymbol("ViewList", "View List", "Other"),
        CategorySymbol("ViewModule", "View Module", "Other"),
        CategorySymbol("ViewQuilt", "View Quilt", "Other"),
        CategorySymbol("ViewSidebar", "View Sidebar", "Other"),
        CategorySymbol("ViewStream", "View Stream", "Other"),
        CategorySymbol("ViewTimeline", "View Timeline", "Other"),
        CategorySymbol("ViewWeek", "View Week", "Other"),
        CategorySymbol("Vignette", "Vignette", "Other"),
        CategorySymbol("Villa", "Villa", "Other"),
        CategorySymbol("Visibility", "Visibility", "Common"),
        CategorySymbol("VisibilityOff", "Visibility Off", "Other"),
        CategorySymbol("VoiceChat", "Voice Chat", "Communication"),
        CategorySymbol("VoiceOverOff", "Voice Over Off", "Other"),
        CategorySymbol("Voicemail", "Voicemail", "Communication"),
        CategorySymbol("Volcano", "Volcano", "Nature & Weather"),
        CategorySymbol("VolumeDown", "Volume Down", "Media & Art"),
        CategorySymbol("VolumeMute", "Volume Mute", "Media & Art"),
        CategorySymbol("VolumeOff", "Volume Off", "Media & Art"),
        CategorySymbol("VolumeUp", "Volume Up", "Media & Art"),
        CategorySymbol("VolunteerActivism", "Volunteer Activism", "Other"),
        CategorySymbol("VpnKey", "Vpn Key", "Security"),
        CategorySymbol("VpnKeyOff", "Vpn Key Off", "Security"),
        CategorySymbol("VpnLock", "Vpn Lock", "Security"),
        CategorySymbol("Vrpano", "Vrpano", "Other"),
        CategorySymbol("Wallet", "Wallet", "Finance"),
        CategorySymbol("Wallpaper", "Wallpaper", "Other"),
        CategorySymbol("Warehouse", "Warehouse", "Other"),
        CategorySymbol("Warning", "Warning", "Common"),
        CategorySymbol("WarningAmber", "Warning Amber", "Symbols"),
        CategorySymbol("Wash", "Wash", "Other"),
        CategorySymbol("Watch", "Watch", "Other"),
        CategorySymbol("WatchLater", "Watch Later", "Other"),
        CategorySymbol("WatchOff", "Watch Off", "Other"),
        CategorySymbol("Water", "Water", "Nature & Weather"),
        CategorySymbol("WaterDamage", "Water Damage", "Nature & Weather"),
        CategorySymbol("WaterDrop", "Water Drop", "Common"),
        CategorySymbol("WaterfallChart", "Waterfall Chart", "Finance"),
        CategorySymbol("Waves", "Waves", "Nature & Weather"),
        CategorySymbol("WavingHand", "Waving Hand", "Other"),
        CategorySymbol("WbAuto", "Wb Auto", "Tools"),
        CategorySymbol("WbCloudy", "Wb Cloudy", "Other"),
        CategorySymbol("WbIncandescent", "Wb Incandescent", "Other"),
        CategorySymbol("WbIridescent", "Wb Iridescent", "Other"),
        CategorySymbol("WbShade", "Wb Shade", "Other"),
        CategorySymbol("WbSunny", "Wb Sunny", "Other"),
        CategorySymbol("WbTwilight", "Wb Twilight", "Other"),
        CategorySymbol("Wc", "Wc", "Other"),
        CategorySymbol("Web", "Web", "Other"),
        CategorySymbol("WebAsset", "Web Asset", "Other"),
        CategorySymbol("WebAssetOff", "Web Asset Off", "Other"),
        CategorySymbol("WebStories", "Web Stories", "Other"),
        CategorySymbol("Webhook", "Webhook", "Other"),
        CategorySymbol("Weekend", "Weekend", "Other"),
        CategorySymbol("West", "West", "Other"),
        CategorySymbol("Whatsapp", "Whatsapp", "Other"),
        CategorySymbol("Whatshot", "Whatshot", "Other"),
        CategorySymbol("WheelchairPickup", "Wheelchair Pickup", "Other"),
        CategorySymbol("WhereToVote", "Where To Vote", "Other"),
        CategorySymbol("Widgets", "Widgets", "Other"),
        CategorySymbol("WidthFull", "Width Full", "Other"),
        CategorySymbol("WidthNormal", "Width Normal", "Other"),
        CategorySymbol("WidthWide", "Width Wide", "Other"),
        CategorySymbol("Wifi", "Wifi", "Communication"),
        CategorySymbol("Wifi1Bar", "Wifi1 Bar", "Food & Drink"),
        CategorySymbol("Wifi2Bar", "Wifi2 Bar", "Food & Drink"),
        CategorySymbol("WifiCalling", "Wifi Calling", "Communication"),
        CategorySymbol("WifiCalling3", "Wifi Calling3", "Communication"),
        CategorySymbol("WifiChannel", "Wifi Channel", "Communication"),
        CategorySymbol("WifiFind", "Wifi Find", "Communication"),
        CategorySymbol("WifiLock", "Wifi Lock", "Communication"),
        CategorySymbol("WifiOff", "Wifi Off", "Communication"),
        CategorySymbol("WifiPassword", "Wifi Password", "Communication"),
        CategorySymbol("WifiProtectedSetup", "Wifi Protected Setup", "Communication"),
        CategorySymbol("WifiTethering", "Wifi Tethering", "Communication"),
        CategorySymbol("WifiTetheringError", "Wifi Tethering Error", "Communication"),
        CategorySymbol("WifiTetheringErrorRounded", "Wifi Tethering Error Rounded", "Communication"),
        CategorySymbol("WifiTetheringOff", "Wifi Tethering Off", "Communication"),
        CategorySymbol("WindPower", "Wind Power", "Nature & Weather"),
        CategorySymbol("Window", "Window", "Home"),
        CategorySymbol("WineBar", "Wine Bar", "Food & Drink"),
        CategorySymbol("Woman", "Woman", "People"),
        CategorySymbol("Woman2", "Woman2", "Other"),
        CategorySymbol("Work", "Work", "Common"),
        CategorySymbol("WorkHistory", "Work History", "Work & Devices"),
        CategorySymbol("WorkOff", "Work Off", "Work & Devices"),
        CategorySymbol("WorkOutline", "Work Outline", "Work & Devices"),
        CategorySymbol("WorkspacePremium", "Workspace Premium", "Other"),
        CategorySymbol("Workspaces", "Workspaces", "Other"),
        CategorySymbol("WrapText", "Wrap Text", "Media & Art"),
        CategorySymbol("WrongLocation", "Wrong Location", "Other"),
        CategorySymbol("Wysiwyg", "Wysiwyg", "Other"),
        CategorySymbol("Yard", "Yard", "Home"),
        CategorySymbol("YoutubeSearchedFor", "Youtube Searched For", "Other"),
        CategorySymbol("ZoomIn", "Zoom In", "Other"),
        CategorySymbol("ZoomInMap", "Zoom In Map", "Travel"),
        CategorySymbol("ZoomOut", "Zoom Out", "Other"),
        CategorySymbol("ZoomOutMap", "Zoom Out Map", "Travel"),
        CategorySymbol("_10k", "10k", "Other"),
        CategorySymbol("_10mp", "10mp", "Other"),
        CategorySymbol("_11mp", "11mp", "Other"),
        CategorySymbol("_123", "123", "Other"),
        CategorySymbol("_12mp", "12mp", "Other"),
        CategorySymbol("_13mp", "13mp", "Other"),
        CategorySymbol("_14mp", "14mp", "Other"),
        CategorySymbol("_15mp", "15mp", "Other"),
        CategorySymbol("_16mp", "16mp", "Other"),
        CategorySymbol("_17mp", "17mp", "Other"),
        CategorySymbol("_18UpRating", "18 Up Rating", "Other"),
        CategorySymbol("_18mp", "18mp", "Other"),
        CategorySymbol("_19mp", "19mp", "Other"),
        CategorySymbol("_1k", "1k", "Other"),
        CategorySymbol("_1kPlus", "1k Plus", "Other"),
        CategorySymbol("_1xMobiledata", "1x Mobiledata", "Other"),
        CategorySymbol("_20mp", "20mp", "Other"),
        CategorySymbol("_21mp", "21mp", "Other"),
        CategorySymbol("_22mp", "22mp", "Other"),
        CategorySymbol("_23mp", "23mp", "Other"),
        CategorySymbol("_24mp", "24mp", "Other"),
        CategorySymbol("_2k", "2k", "Other"),
        CategorySymbol("_2kPlus", "2k Plus", "Other"),
        CategorySymbol("_2mp", "2mp", "Other"),
        CategorySymbol("_30fps", "30fps", "Other"),
        CategorySymbol("_30fpsSelect", "30fps Select", "Other"),
        CategorySymbol("_360", "360", "Other"),
        CategorySymbol("_3dRotation", "3d Rotation", "Other"),
        CategorySymbol("_3gMobiledata", "3g Mobiledata", "Other"),
        CategorySymbol("_3k", "3k", "Other"),
        CategorySymbol("_3kPlus", "3k Plus", "Other"),
        CategorySymbol("_3mp", "3mp", "Other"),
        CategorySymbol("_3p", "3p", "Other"),
        CategorySymbol("_4gMobiledata", "4g Mobiledata", "Other"),
        CategorySymbol("_4gPlusMobiledata", "4g Plus Mobiledata", "Other"),
        CategorySymbol("_4k", "4k", "Other"),
        CategorySymbol("_4kPlus", "4k Plus", "Other"),
        CategorySymbol("_4mp", "4mp", "Other"),
        CategorySymbol("_5g", "5g", "Other"),
        CategorySymbol("_5k", "5k", "Other"),
        CategorySymbol("_5kPlus", "5k Plus", "Other"),
        CategorySymbol("_5mp", "5mp", "Other"),
        CategorySymbol("_60fps", "60fps", "Other"),
        CategorySymbol("_60fpsSelect", "60fps Select", "Other"),
        CategorySymbol("_6FtApart", "6 Ft Apart", "Other"),
        CategorySymbol("_6k", "6k", "Other"),
        CategorySymbol("_6kPlus", "6k Plus", "Other"),
        CategorySymbol("_6mp", "6mp", "Other"),
        CategorySymbol("_7k", "7k", "Other"),
        CategorySymbol("_7kPlus", "7k Plus", "Other"),
        CategorySymbol("_7mp", "7mp", "Other"),
        CategorySymbol("_8k", "8k", "Other"),
        CategorySymbol("_8kPlus", "8k Plus", "Other"),
        CategorySymbol("_8mp", "8mp", "Other"),
        CategorySymbol("_9k", "9k", "Other"),
        CategorySymbol("_9kPlus", "9k Plus", "Other"),
        CategorySymbol("_9mp", "9mp", "Other"),
    )

    private val byKey = all.associateBy { it.key.lowercase() }
    val groups: List<String> = listOf(
        "Common",
        "Food & Drink",
        "Shopping",
        "Transport",
        "Home",
        "Finance",
        "Health",
        "Leisure",
        "Work & Devices",
        "People",
        "Travel",
        "Nature & Weather",
        "Communication",
        "Media & Art",
        "Security",
        "Tools",
        "Symbols",
        "Other",
    )

    fun find(key: String?): CategorySymbol? {
        val needle = key?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return byKey[needle.lowercase()]
    }

    fun contains(key: String?): Boolean = find(key) != null

    fun filter(query: String, group: String?): List<CategorySymbol> {
        val needle = query.trim().lowercase()
        return all.filter { symbol ->
            (group == null || symbol.group == group) &&
                (
                    needle.isEmpty() ||
                        symbol.label.lowercase().contains(needle) ||
                        symbol.group.lowercase().contains(needle) ||
                        symbol.key.lowercase().contains(needle)
                    )
        }
    }

    fun iconFor(key: String?): ImageVector {
        val canonical = find(key)?.key ?: return Icons.Filled.Category
        return when (canonical.firstOrNull()) {
            'A' -> iconA(canonical)
            'B' -> iconB(canonical)
            'C' -> iconC(canonical)
            'D' -> iconD(canonical)
            'E' -> iconE(canonical)
            'F' -> iconF(canonical)
            'G' -> iconG(canonical)
            'H' -> iconH(canonical)
            'I' -> iconI(canonical)
            'J' -> iconJ(canonical)
            'K' -> iconK(canonical)
            'L' -> iconL(canonical)
            'M' -> iconM(canonical)
            'N' -> iconN(canonical)
            'O' -> iconO(canonical)
            'P' -> iconP(canonical)
            'Q' -> iconQ(canonical)
            'R' -> iconR(canonical)
            'S' -> iconS(canonical)
            'T' -> iconT(canonical)
            'U' -> iconU(canonical)
            'V' -> iconV(canonical)
            'W' -> iconW(canonical)
            'Y' -> iconY(canonical)
            'Z' -> iconZ(canonical)
            '_' -> iconUnderscore(canonical)
            else -> Icons.Filled.Category
        }
    }

    private fun iconA(key: String): ImageVector = when (key) {
        "Abc" -> Icons.Filled.Abc
        "AcUnit" -> Icons.Filled.AcUnit
        "AccessAlarm" -> Icons.Filled.AccessAlarm
        "AccessAlarms" -> Icons.Filled.AccessAlarms
        "AccessTime" -> Icons.Filled.AccessTime
        "AccessTimeFilled" -> Icons.Filled.AccessTimeFilled
        "Accessibility" -> Icons.Filled.Accessibility
        "AccessibilityNew" -> Icons.Filled.AccessibilityNew
        "Accessible" -> Icons.Filled.Accessible
        "AccessibleForward" -> Icons.Filled.AccessibleForward
        "AccountBalance" -> Icons.Filled.AccountBalance
        "AccountBalanceWallet" -> Icons.Filled.AccountBalanceWallet
        "AccountBox" -> Icons.Filled.AccountBox
        "AccountCircle" -> Icons.Filled.AccountCircle
        "AccountTree" -> Icons.Filled.AccountTree
        "AdUnits" -> Icons.Filled.AdUnits
        "Adb" -> Icons.Filled.Adb
        "Add" -> Icons.Filled.Add
        "AddAPhoto" -> Icons.Filled.AddAPhoto
        "AddAlarm" -> Icons.Filled.AddAlarm
        "AddAlert" -> Icons.Filled.AddAlert
        "AddBox" -> Icons.Filled.AddBox
        "AddBusiness" -> Icons.Filled.AddBusiness
        "AddCard" -> Icons.Filled.AddCard
        "AddChart" -> Icons.Filled.AddChart
        "AddCircle" -> Icons.Filled.AddCircle
        "AddCircleOutline" -> Icons.Filled.AddCircleOutline
        "AddComment" -> Icons.Filled.AddComment
        "AddHome" -> Icons.Filled.AddHome
        "AddHomeWork" -> Icons.Filled.AddHomeWork
        "AddIcCall" -> Icons.Filled.AddIcCall
        "AddLink" -> Icons.Filled.AddLink
        "AddLocation" -> Icons.Filled.AddLocation
        "AddLocationAlt" -> Icons.Filled.AddLocationAlt
        "AddModerator" -> Icons.Filled.AddModerator
        "AddPhotoAlternate" -> Icons.Filled.AddPhotoAlternate
        "AddReaction" -> Icons.Filled.AddReaction
        "AddRoad" -> Icons.Filled.AddRoad
        "AddShoppingCart" -> Icons.Filled.AddShoppingCart
        "AddTask" -> Icons.Filled.AddTask
        "AddToDrive" -> Icons.Filled.AddToDrive
        "AddToHomeScreen" -> Icons.Filled.AddToHomeScreen
        "AddToPhotos" -> Icons.Filled.AddToPhotos
        "AddToQueue" -> Icons.Filled.AddToQueue
        "Addchart" -> Icons.Filled.Addchart
        "AdfScanner" -> Icons.Filled.AdfScanner
        "Adjust" -> Icons.Filled.Adjust
        "AdminPanelSettings" -> Icons.Filled.AdminPanelSettings
        "AdsClick" -> Icons.Filled.AdsClick
        "Agriculture" -> Icons.Filled.Agriculture
        "Air" -> Icons.Filled.Air
        "AirlineSeatFlat" -> Icons.Filled.AirlineSeatFlat
        "AirlineSeatFlatAngled" -> Icons.Filled.AirlineSeatFlatAngled
        "AirlineSeatIndividualSuite" -> Icons.Filled.AirlineSeatIndividualSuite
        "AirlineSeatLegroomExtra" -> Icons.Filled.AirlineSeatLegroomExtra
        "AirlineSeatLegroomNormal" -> Icons.Filled.AirlineSeatLegroomNormal
        "AirlineSeatLegroomReduced" -> Icons.Filled.AirlineSeatLegroomReduced
        "AirlineSeatReclineExtra" -> Icons.Filled.AirlineSeatReclineExtra
        "AirlineSeatReclineNormal" -> Icons.Filled.AirlineSeatReclineNormal
        "AirlineStops" -> Icons.Filled.AirlineStops
        "Airlines" -> Icons.Filled.Airlines
        "AirplaneTicket" -> Icons.Filled.AirplaneTicket
        "AirplanemodeActive" -> Icons.Filled.AirplanemodeActive
        "AirplanemodeInactive" -> Icons.Filled.AirplanemodeInactive
        "Airplay" -> Icons.Filled.Airplay
        "AirportShuttle" -> Icons.Filled.AirportShuttle
        "Alarm" -> Icons.Filled.Alarm
        "AlarmAdd" -> Icons.Filled.AlarmAdd
        "AlarmOff" -> Icons.Filled.AlarmOff
        "AlarmOn" -> Icons.Filled.AlarmOn
        "Album" -> Icons.Filled.Album
        "AlignHorizontalCenter" -> Icons.Filled.AlignHorizontalCenter
        "AlignHorizontalLeft" -> Icons.Filled.AlignHorizontalLeft
        "AlignHorizontalRight" -> Icons.Filled.AlignHorizontalRight
        "AlignVerticalBottom" -> Icons.Filled.AlignVerticalBottom
        "AlignVerticalCenter" -> Icons.Filled.AlignVerticalCenter
        "AlignVerticalTop" -> Icons.Filled.AlignVerticalTop
        "AllInbox" -> Icons.Filled.AllInbox
        "AllInclusive" -> Icons.Filled.AllInclusive
        "AllOut" -> Icons.Filled.AllOut
        "AltRoute" -> Icons.Filled.AltRoute
        "AlternateEmail" -> Icons.Filled.AlternateEmail
        "AmpStories" -> Icons.Filled.AmpStories
        "Analytics" -> Icons.Filled.Analytics
        "Anchor" -> Icons.Filled.Anchor
        "Android" -> Icons.Filled.Android
        "Animation" -> Icons.Filled.Animation
        "Announcement" -> Icons.Filled.Announcement
        "Aod" -> Icons.Filled.Aod
        "Apartment" -> Icons.Filled.Apartment
        "Api" -> Icons.Filled.Api
        "AppBlocking" -> Icons.Filled.AppBlocking
        "AppRegistration" -> Icons.Filled.AppRegistration
        "AppSettingsAlt" -> Icons.Filled.AppSettingsAlt
        "AppShortcut" -> Icons.Filled.AppShortcut
        "Approval" -> Icons.Filled.Approval
        "Apps" -> Icons.Filled.Apps
        "AppsOutage" -> Icons.Filled.AppsOutage
        "Architecture" -> Icons.Filled.Architecture
        "Archive" -> Icons.Filled.Archive
        "AreaChart" -> Icons.Filled.AreaChart
        "ArrowBack" -> Icons.Filled.ArrowBack
        "ArrowBackIos" -> Icons.Filled.ArrowBackIos
        "ArrowBackIosNew" -> Icons.Filled.ArrowBackIosNew
        "ArrowCircleDown" -> Icons.Filled.ArrowCircleDown
        "ArrowCircleLeft" -> Icons.Filled.ArrowCircleLeft
        "ArrowCircleRight" -> Icons.Filled.ArrowCircleRight
        "ArrowCircleUp" -> Icons.Filled.ArrowCircleUp
        "ArrowDownward" -> Icons.Filled.ArrowDownward
        "ArrowDropDown" -> Icons.Filled.ArrowDropDown
        "ArrowDropDownCircle" -> Icons.Filled.ArrowDropDownCircle
        "ArrowDropUp" -> Icons.Filled.ArrowDropUp
        "ArrowForward" -> Icons.Filled.ArrowForward
        "ArrowForwardIos" -> Icons.Filled.ArrowForwardIos
        "ArrowLeft" -> Icons.Filled.ArrowLeft
        "ArrowOutward" -> Icons.Filled.ArrowOutward
        "ArrowRight" -> Icons.Filled.ArrowRight
        "ArrowRightAlt" -> Icons.Filled.ArrowRightAlt
        "ArrowUpward" -> Icons.Filled.ArrowUpward
        "ArtTrack" -> Icons.Filled.ArtTrack
        "Article" -> Icons.Filled.Article
        "AspectRatio" -> Icons.Filled.AspectRatio
        "Assessment" -> Icons.Filled.Assessment
        "Assignment" -> Icons.Filled.Assignment
        "AssignmentInd" -> Icons.Filled.AssignmentInd
        "AssignmentLate" -> Icons.Filled.AssignmentLate
        "AssignmentReturn" -> Icons.Filled.AssignmentReturn
        "AssignmentReturned" -> Icons.Filled.AssignmentReturned
        "AssignmentTurnedIn" -> Icons.Filled.AssignmentTurnedIn
        "AssistWalker" -> Icons.Filled.AssistWalker
        "Assistant" -> Icons.Filled.Assistant
        "AssistantDirection" -> Icons.Filled.AssistantDirection
        "AssistantPhoto" -> Icons.Filled.AssistantPhoto
        "AssuredWorkload" -> Icons.Filled.AssuredWorkload
        "Atm" -> Icons.Filled.Atm
        "AttachEmail" -> Icons.Filled.AttachEmail
        "AttachFile" -> Icons.Filled.AttachFile
        "AttachMoney" -> Icons.Filled.AttachMoney
        "Attachment" -> Icons.Filled.Attachment
        "Attractions" -> Icons.Filled.Attractions
        "Attribution" -> Icons.Filled.Attribution
        "AudioFile" -> Icons.Filled.AudioFile
        "Audiotrack" -> Icons.Filled.Audiotrack
        "AutoAwesome" -> Icons.Filled.AutoAwesome
        "AutoAwesomeMosaic" -> Icons.Filled.AutoAwesomeMosaic
        "AutoAwesomeMotion" -> Icons.Filled.AutoAwesomeMotion
        "AutoDelete" -> Icons.Filled.AutoDelete
        "AutoFixHigh" -> Icons.Filled.AutoFixHigh
        "AutoFixNormal" -> Icons.Filled.AutoFixNormal
        "AutoFixOff" -> Icons.Filled.AutoFixOff
        "AutoGraph" -> Icons.Filled.AutoGraph
        "AutoMode" -> Icons.Filled.AutoMode
        "AutoStories" -> Icons.Filled.AutoStories
        "AutofpsSelect" -> Icons.Filled.AutofpsSelect
        "Autorenew" -> Icons.Filled.Autorenew
        "AvTimer" -> Icons.Filled.AvTimer
        else -> Icons.Filled.Category
    }

    private fun iconB(key: String): ImageVector = when (key) {
        "BabyChangingStation" -> Icons.Filled.BabyChangingStation
        "BackHand" -> Icons.Filled.BackHand
        "Backpack" -> Icons.Filled.Backpack
        "Backspace" -> Icons.Filled.Backspace
        "Backup" -> Icons.Filled.Backup
        "BackupTable" -> Icons.Filled.BackupTable
        "Badge" -> Icons.Filled.Badge
        "BakeryDining" -> Icons.Filled.BakeryDining
        "Balance" -> Icons.Filled.Balance
        "Balcony" -> Icons.Filled.Balcony
        "Ballot" -> Icons.Filled.Ballot
        "BarChart" -> Icons.Filled.BarChart
        "BatchPrediction" -> Icons.Filled.BatchPrediction
        "Bathroom" -> Icons.Filled.Bathroom
        "Bathtub" -> Icons.Filled.Bathtub
        "Battery0Bar" -> Icons.Filled.Battery0Bar
        "Battery1Bar" -> Icons.Filled.Battery1Bar
        "Battery2Bar" -> Icons.Filled.Battery2Bar
        "Battery3Bar" -> Icons.Filled.Battery3Bar
        "Battery4Bar" -> Icons.Filled.Battery4Bar
        "Battery5Bar" -> Icons.Filled.Battery5Bar
        "Battery6Bar" -> Icons.Filled.Battery6Bar
        "BatteryAlert" -> Icons.Filled.BatteryAlert
        "BatteryChargingFull" -> Icons.Filled.BatteryChargingFull
        "BatteryFull" -> Icons.Filled.BatteryFull
        "BatterySaver" -> Icons.Filled.BatterySaver
        "BatteryStd" -> Icons.Filled.BatteryStd
        "BatteryUnknown" -> Icons.Filled.BatteryUnknown
        "BeachAccess" -> Icons.Filled.BeachAccess
        "Bed" -> Icons.Filled.Bed
        "BedroomBaby" -> Icons.Filled.BedroomBaby
        "BedroomChild" -> Icons.Filled.BedroomChild
        "BedroomParent" -> Icons.Filled.BedroomParent
        "Bedtime" -> Icons.Filled.Bedtime
        "BedtimeOff" -> Icons.Filled.BedtimeOff
        "Beenhere" -> Icons.Filled.Beenhere
        "Bento" -> Icons.Filled.Bento
        "BikeScooter" -> Icons.Filled.BikeScooter
        "Biotech" -> Icons.Filled.Biotech
        "Blender" -> Icons.Filled.Blender
        "Blind" -> Icons.Filled.Blind
        "Blinds" -> Icons.Filled.Blinds
        "BlindsClosed" -> Icons.Filled.BlindsClosed
        "Block" -> Icons.Filled.Block
        "Bloodtype" -> Icons.Filled.Bloodtype
        "Bluetooth" -> Icons.Filled.Bluetooth
        "BluetoothAudio" -> Icons.Filled.BluetoothAudio
        "BluetoothConnected" -> Icons.Filled.BluetoothConnected
        "BluetoothDisabled" -> Icons.Filled.BluetoothDisabled
        "BluetoothDrive" -> Icons.Filled.BluetoothDrive
        "BluetoothSearching" -> Icons.Filled.BluetoothSearching
        "BlurCircular" -> Icons.Filled.BlurCircular
        "BlurLinear" -> Icons.Filled.BlurLinear
        "BlurOff" -> Icons.Filled.BlurOff
        "BlurOn" -> Icons.Filled.BlurOn
        "Bolt" -> Icons.Filled.Bolt
        "Book" -> Icons.Filled.Book
        "BookOnline" -> Icons.Filled.BookOnline
        "Bookmark" -> Icons.Filled.Bookmark
        "BookmarkAdd" -> Icons.Filled.BookmarkAdd
        "BookmarkAdded" -> Icons.Filled.BookmarkAdded
        "BookmarkBorder" -> Icons.Filled.BookmarkBorder
        "BookmarkRemove" -> Icons.Filled.BookmarkRemove
        "Bookmarks" -> Icons.Filled.Bookmarks
        "BorderAll" -> Icons.Filled.BorderAll
        "BorderBottom" -> Icons.Filled.BorderBottom
        "BorderClear" -> Icons.Filled.BorderClear
        "BorderColor" -> Icons.Filled.BorderColor
        "BorderHorizontal" -> Icons.Filled.BorderHorizontal
        "BorderInner" -> Icons.Filled.BorderInner
        "BorderLeft" -> Icons.Filled.BorderLeft
        "BorderOuter" -> Icons.Filled.BorderOuter
        "BorderRight" -> Icons.Filled.BorderRight
        "BorderStyle" -> Icons.Filled.BorderStyle
        "BorderTop" -> Icons.Filled.BorderTop
        "BorderVertical" -> Icons.Filled.BorderVertical
        "Boy" -> Icons.Filled.Boy
        "BrandingWatermark" -> Icons.Filled.BrandingWatermark
        "BreakfastDining" -> Icons.Filled.BreakfastDining
        "Brightness1" -> Icons.Filled.Brightness1
        "Brightness2" -> Icons.Filled.Brightness2
        "Brightness3" -> Icons.Filled.Brightness3
        "Brightness4" -> Icons.Filled.Brightness4
        "Brightness5" -> Icons.Filled.Brightness5
        "Brightness6" -> Icons.Filled.Brightness6
        "Brightness7" -> Icons.Filled.Brightness7
        "BrightnessAuto" -> Icons.Filled.BrightnessAuto
        "BrightnessHigh" -> Icons.Filled.BrightnessHigh
        "BrightnessLow" -> Icons.Filled.BrightnessLow
        "BrightnessMedium" -> Icons.Filled.BrightnessMedium
        "BroadcastOnHome" -> Icons.Filled.BroadcastOnHome
        "BroadcastOnPersonal" -> Icons.Filled.BroadcastOnPersonal
        "BrokenImage" -> Icons.Filled.BrokenImage
        "BrowseGallery" -> Icons.Filled.BrowseGallery
        "BrowserNotSupported" -> Icons.Filled.BrowserNotSupported
        "BrowserUpdated" -> Icons.Filled.BrowserUpdated
        "BrunchDining" -> Icons.Filled.BrunchDining
        "Brush" -> Icons.Filled.Brush
        "BubbleChart" -> Icons.Filled.BubbleChart
        "BugReport" -> Icons.Filled.BugReport
        "Build" -> Icons.Filled.Build
        "BuildCircle" -> Icons.Filled.BuildCircle
        "Bungalow" -> Icons.Filled.Bungalow
        "BurstMode" -> Icons.Filled.BurstMode
        "BusAlert" -> Icons.Filled.BusAlert
        "Business" -> Icons.Filled.Business
        "BusinessCenter" -> Icons.Filled.BusinessCenter
        else -> Icons.Filled.Category
    }

    private fun iconC(key: String): ImageVector = when (key) {
        "Cabin" -> Icons.Filled.Cabin
        "Cable" -> Icons.Filled.Cable
        "Cached" -> Icons.Filled.Cached
        "Cake" -> Icons.Filled.Cake
        "Calculate" -> Icons.Filled.Calculate
        "CalendarMonth" -> Icons.Filled.CalendarMonth
        "CalendarToday" -> Icons.Filled.CalendarToday
        "CalendarViewDay" -> Icons.Filled.CalendarViewDay
        "CalendarViewMonth" -> Icons.Filled.CalendarViewMonth
        "CalendarViewWeek" -> Icons.Filled.CalendarViewWeek
        "Call" -> Icons.Filled.Call
        "CallEnd" -> Icons.Filled.CallEnd
        "CallMade" -> Icons.Filled.CallMade
        "CallMerge" -> Icons.Filled.CallMerge
        "CallMissed" -> Icons.Filled.CallMissed
        "CallMissedOutgoing" -> Icons.Filled.CallMissedOutgoing
        "CallReceived" -> Icons.Filled.CallReceived
        "CallSplit" -> Icons.Filled.CallSplit
        "CallToAction" -> Icons.Filled.CallToAction
        "Camera" -> Icons.Filled.Camera
        "CameraAlt" -> Icons.Filled.CameraAlt
        "CameraEnhance" -> Icons.Filled.CameraEnhance
        "CameraFront" -> Icons.Filled.CameraFront
        "CameraIndoor" -> Icons.Filled.CameraIndoor
        "CameraOutdoor" -> Icons.Filled.CameraOutdoor
        "CameraRear" -> Icons.Filled.CameraRear
        "CameraRoll" -> Icons.Filled.CameraRoll
        "Cameraswitch" -> Icons.Filled.Cameraswitch
        "Campaign" -> Icons.Filled.Campaign
        "Cancel" -> Icons.Filled.Cancel
        "CancelPresentation" -> Icons.Filled.CancelPresentation
        "CancelScheduleSend" -> Icons.Filled.CancelScheduleSend
        "CandlestickChart" -> Icons.Filled.CandlestickChart
        "CarCrash" -> Icons.Filled.CarCrash
        "CarRental" -> Icons.Filled.CarRental
        "CarRepair" -> Icons.Filled.CarRepair
        "CardGiftcard" -> Icons.Filled.CardGiftcard
        "CardMembership" -> Icons.Filled.CardMembership
        "CardTravel" -> Icons.Filled.CardTravel
        "Carpenter" -> Icons.Filled.Carpenter
        "Cases" -> Icons.Filled.Cases
        "Casino" -> Icons.Filled.Casino
        "Cast" -> Icons.Filled.Cast
        "CastConnected" -> Icons.Filled.CastConnected
        "CastForEducation" -> Icons.Filled.CastForEducation
        "Castle" -> Icons.Filled.Castle
        "CatchingPokemon" -> Icons.Filled.CatchingPokemon
        "Category" -> Icons.Filled.Category
        "Celebration" -> Icons.Filled.Celebration
        "CellTower" -> Icons.Filled.CellTower
        "CellWifi" -> Icons.Filled.CellWifi
        "CenterFocusStrong" -> Icons.Filled.CenterFocusStrong
        "CenterFocusWeak" -> Icons.Filled.CenterFocusWeak
        "Chair" -> Icons.Filled.Chair
        "ChairAlt" -> Icons.Filled.ChairAlt
        "Chalet" -> Icons.Filled.Chalet
        "ChangeCircle" -> Icons.Filled.ChangeCircle
        "ChangeHistory" -> Icons.Filled.ChangeHistory
        "ChargingStation" -> Icons.Filled.ChargingStation
        "Chat" -> Icons.Filled.Chat
        "ChatBubble" -> Icons.Filled.ChatBubble
        "ChatBubbleOutline" -> Icons.Filled.ChatBubbleOutline
        "Check" -> Icons.Filled.Check
        "CheckBox" -> Icons.Filled.CheckBox
        "CheckBoxOutlineBlank" -> Icons.Filled.CheckBoxOutlineBlank
        "CheckCircle" -> Icons.Filled.CheckCircle
        "CheckCircleOutline" -> Icons.Filled.CheckCircleOutline
        "Checklist" -> Icons.Filled.Checklist
        "ChecklistRtl" -> Icons.Filled.ChecklistRtl
        "Checkroom" -> Icons.Filled.Checkroom
        "ChevronLeft" -> Icons.Filled.ChevronLeft
        "ChevronRight" -> Icons.Filled.ChevronRight
        "ChildCare" -> Icons.Filled.ChildCare
        "ChildFriendly" -> Icons.Filled.ChildFriendly
        "ChromeReaderMode" -> Icons.Filled.ChromeReaderMode
        "Church" -> Icons.Filled.Church
        "Circle" -> Icons.Filled.Circle
        "CircleNotifications" -> Icons.Filled.CircleNotifications
        "Class" -> Icons.Filled.Class
        "CleanHands" -> Icons.Filled.CleanHands
        "CleaningServices" -> Icons.Filled.CleaningServices
        "Clear" -> Icons.Filled.Clear
        "ClearAll" -> Icons.Filled.ClearAll
        "Close" -> Icons.Filled.Close
        "CloseFullscreen" -> Icons.Filled.CloseFullscreen
        "ClosedCaption" -> Icons.Filled.ClosedCaption
        "ClosedCaptionDisabled" -> Icons.Filled.ClosedCaptionDisabled
        "ClosedCaptionOff" -> Icons.Filled.ClosedCaptionOff
        "Cloud" -> Icons.Filled.Cloud
        "CloudCircle" -> Icons.Filled.CloudCircle
        "CloudDone" -> Icons.Filled.CloudDone
        "CloudDownload" -> Icons.Filled.CloudDownload
        "CloudOff" -> Icons.Filled.CloudOff
        "CloudQueue" -> Icons.Filled.CloudQueue
        "CloudSync" -> Icons.Filled.CloudSync
        "CloudUpload" -> Icons.Filled.CloudUpload
        "Co2" -> Icons.Filled.Co2
        "CoPresent" -> Icons.Filled.CoPresent
        "Code" -> Icons.Filled.Code
        "CodeOff" -> Icons.Filled.CodeOff
        "Coffee" -> Icons.Filled.Coffee
        "CoffeeMaker" -> Icons.Filled.CoffeeMaker
        "Collections" -> Icons.Filled.Collections
        "CollectionsBookmark" -> Icons.Filled.CollectionsBookmark
        "ColorLens" -> Icons.Filled.ColorLens
        "Colorize" -> Icons.Filled.Colorize
        "Comment" -> Icons.Filled.Comment
        "CommentBank" -> Icons.Filled.CommentBank
        "CommentsDisabled" -> Icons.Filled.CommentsDisabled
        "Commit" -> Icons.Filled.Commit
        "Commute" -> Icons.Filled.Commute
        "Compare" -> Icons.Filled.Compare
        "CompareArrows" -> Icons.Filled.CompareArrows
        "CompassCalibration" -> Icons.Filled.CompassCalibration
        "Compost" -> Icons.Filled.Compost
        "Compress" -> Icons.Filled.Compress
        "Computer" -> Icons.Filled.Computer
        "ConfirmationNumber" -> Icons.Filled.ConfirmationNumber
        "ConnectWithoutContact" -> Icons.Filled.ConnectWithoutContact
        "ConnectedTv" -> Icons.Filled.ConnectedTv
        "ConnectingAirports" -> Icons.Filled.ConnectingAirports
        "Construction" -> Icons.Filled.Construction
        "ContactEmergency" -> Icons.Filled.ContactEmergency
        "ContactMail" -> Icons.Filled.ContactMail
        "ContactPage" -> Icons.Filled.ContactPage
        "ContactPhone" -> Icons.Filled.ContactPhone
        "ContactSupport" -> Icons.Filled.ContactSupport
        "Contactless" -> Icons.Filled.Contactless
        "Contacts" -> Icons.Filled.Contacts
        "ContentCopy" -> Icons.Filled.ContentCopy
        "ContentCut" -> Icons.Filled.ContentCut
        "ContentPaste" -> Icons.Filled.ContentPaste
        "ContentPasteGo" -> Icons.Filled.ContentPasteGo
        "ContentPasteOff" -> Icons.Filled.ContentPasteOff
        "ContentPasteSearch" -> Icons.Filled.ContentPasteSearch
        "Contrast" -> Icons.Filled.Contrast
        "ControlCamera" -> Icons.Filled.ControlCamera
        "ControlPoint" -> Icons.Filled.ControlPoint
        "ControlPointDuplicate" -> Icons.Filled.ControlPointDuplicate
        "Cookie" -> Icons.Filled.Cookie
        "CopyAll" -> Icons.Filled.CopyAll
        "Copyright" -> Icons.Filled.Copyright
        "Coronavirus" -> Icons.Filled.Coronavirus
        "CorporateFare" -> Icons.Filled.CorporateFare
        "Cottage" -> Icons.Filled.Cottage
        "Countertops" -> Icons.Filled.Countertops
        "Create" -> Icons.Filled.Create
        "CreateNewFolder" -> Icons.Filled.CreateNewFolder
        "CreditCard" -> Icons.Filled.CreditCard
        "CreditCardOff" -> Icons.Filled.CreditCardOff
        "CreditScore" -> Icons.Filled.CreditScore
        "Crib" -> Icons.Filled.Crib
        "CrisisAlert" -> Icons.Filled.CrisisAlert
        "Crop" -> Icons.Filled.Crop
        "Crop169" -> Icons.Filled.Crop169
        "Crop32" -> Icons.Filled.Crop32
        "Crop54" -> Icons.Filled.Crop54
        "Crop75" -> Icons.Filled.Crop75
        "CropDin" -> Icons.Filled.CropDin
        "CropFree" -> Icons.Filled.CropFree
        "CropLandscape" -> Icons.Filled.CropLandscape
        "CropOriginal" -> Icons.Filled.CropOriginal
        "CropPortrait" -> Icons.Filled.CropPortrait
        "CropRotate" -> Icons.Filled.CropRotate
        "CropSquare" -> Icons.Filled.CropSquare
        "CrueltyFree" -> Icons.Filled.CrueltyFree
        "Css" -> Icons.Filled.Css
        "CurrencyBitcoin" -> Icons.Filled.CurrencyBitcoin
        "CurrencyExchange" -> Icons.Filled.CurrencyExchange
        "CurrencyFranc" -> Icons.Filled.CurrencyFranc
        "CurrencyLira" -> Icons.Filled.CurrencyLira
        "CurrencyPound" -> Icons.Filled.CurrencyPound
        "CurrencyRuble" -> Icons.Filled.CurrencyRuble
        "CurrencyRupee" -> Icons.Filled.CurrencyRupee
        "CurrencyYen" -> Icons.Filled.CurrencyYen
        "CurrencyYuan" -> Icons.Filled.CurrencyYuan
        "Curtains" -> Icons.Filled.Curtains
        "CurtainsClosed" -> Icons.Filled.CurtainsClosed
        "Cyclone" -> Icons.Filled.Cyclone
        else -> Icons.Filled.Category
    }

    private fun iconD(key: String): ImageVector = when (key) {
        "Dangerous" -> Icons.Filled.Dangerous
        "DarkMode" -> Icons.Filled.DarkMode
        "Dashboard" -> Icons.Filled.Dashboard
        "DashboardCustomize" -> Icons.Filled.DashboardCustomize
        "DataArray" -> Icons.Filled.DataArray
        "DataExploration" -> Icons.Filled.DataExploration
        "DataObject" -> Icons.Filled.DataObject
        "DataSaverOff" -> Icons.Filled.DataSaverOff
        "DataSaverOn" -> Icons.Filled.DataSaverOn
        "DataThresholding" -> Icons.Filled.DataThresholding
        "DataUsage" -> Icons.Filled.DataUsage
        "Dataset" -> Icons.Filled.Dataset
        "DatasetLinked" -> Icons.Filled.DatasetLinked
        "DateRange" -> Icons.Filled.DateRange
        "Deblur" -> Icons.Filled.Deblur
        "Deck" -> Icons.Filled.Deck
        "Dehaze" -> Icons.Filled.Dehaze
        "Delete" -> Icons.Filled.Delete
        "DeleteForever" -> Icons.Filled.DeleteForever
        "DeleteOutline" -> Icons.Filled.DeleteOutline
        "DeleteSweep" -> Icons.Filled.DeleteSweep
        "DeliveryDining" -> Icons.Filled.DeliveryDining
        "DensityLarge" -> Icons.Filled.DensityLarge
        "DensityMedium" -> Icons.Filled.DensityMedium
        "DensitySmall" -> Icons.Filled.DensitySmall
        "DepartureBoard" -> Icons.Filled.DepartureBoard
        "Description" -> Icons.Filled.Description
        "Deselect" -> Icons.Filled.Deselect
        "DesignServices" -> Icons.Filled.DesignServices
        "Desk" -> Icons.Filled.Desk
        "DesktopAccessDisabled" -> Icons.Filled.DesktopAccessDisabled
        "DesktopMac" -> Icons.Filled.DesktopMac
        "DesktopWindows" -> Icons.Filled.DesktopWindows
        "Details" -> Icons.Filled.Details
        "DeveloperBoard" -> Icons.Filled.DeveloperBoard
        "DeveloperBoardOff" -> Icons.Filled.DeveloperBoardOff
        "DeveloperMode" -> Icons.Filled.DeveloperMode
        "DeviceHub" -> Icons.Filled.DeviceHub
        "DeviceThermostat" -> Icons.Filled.DeviceThermostat
        "DeviceUnknown" -> Icons.Filled.DeviceUnknown
        "Devices" -> Icons.Filled.Devices
        "DevicesFold" -> Icons.Filled.DevicesFold
        "DevicesOther" -> Icons.Filled.DevicesOther
        "DialerSip" -> Icons.Filled.DialerSip
        "Dialpad" -> Icons.Filled.Dialpad
        "Diamond" -> Icons.Filled.Diamond
        "Difference" -> Icons.Filled.Difference
        "Dining" -> Icons.Filled.Dining
        "DinnerDining" -> Icons.Filled.DinnerDining
        "Directions" -> Icons.Filled.Directions
        "DirectionsBike" -> Icons.Filled.DirectionsBike
        "DirectionsBoat" -> Icons.Filled.DirectionsBoat
        "DirectionsBoatFilled" -> Icons.Filled.DirectionsBoatFilled
        "DirectionsBus" -> Icons.Filled.DirectionsBus
        "DirectionsBusFilled" -> Icons.Filled.DirectionsBusFilled
        "DirectionsCar" -> Icons.Filled.DirectionsCar
        "DirectionsCarFilled" -> Icons.Filled.DirectionsCarFilled
        "DirectionsOff" -> Icons.Filled.DirectionsOff
        "DirectionsRailway" -> Icons.Filled.DirectionsRailway
        "DirectionsRailwayFilled" -> Icons.Filled.DirectionsRailwayFilled
        "DirectionsRun" -> Icons.Filled.DirectionsRun
        "DirectionsSubway" -> Icons.Filled.DirectionsSubway
        "DirectionsSubwayFilled" -> Icons.Filled.DirectionsSubwayFilled
        "DirectionsTransit" -> Icons.Filled.DirectionsTransit
        "DirectionsTransitFilled" -> Icons.Filled.DirectionsTransitFilled
        "DirectionsWalk" -> Icons.Filled.DirectionsWalk
        "DirtyLens" -> Icons.Filled.DirtyLens
        "DisabledByDefault" -> Icons.Filled.DisabledByDefault
        "DisabledVisible" -> Icons.Filled.DisabledVisible
        "DiscFull" -> Icons.Filled.DiscFull
        "Discount" -> Icons.Filled.Discount
        "DisplaySettings" -> Icons.Filled.DisplaySettings
        "Diversity1" -> Icons.Filled.Diversity1
        "Diversity2" -> Icons.Filled.Diversity2
        "Diversity3" -> Icons.Filled.Diversity3
        "Dns" -> Icons.Filled.Dns
        "DoDisturb" -> Icons.Filled.DoDisturb
        "DoDisturbAlt" -> Icons.Filled.DoDisturbAlt
        "DoDisturbOff" -> Icons.Filled.DoDisturbOff
        "DoDisturbOn" -> Icons.Filled.DoDisturbOn
        "DoNotDisturb" -> Icons.Filled.DoNotDisturb
        "DoNotDisturbAlt" -> Icons.Filled.DoNotDisturbAlt
        "DoNotDisturbOff" -> Icons.Filled.DoNotDisturbOff
        "DoNotDisturbOn" -> Icons.Filled.DoNotDisturbOn
        "DoNotDisturbOnTotalSilence" -> Icons.Filled.DoNotDisturbOnTotalSilence
        "DoNotStep" -> Icons.Filled.DoNotStep
        "DoNotTouch" -> Icons.Filled.DoNotTouch
        "Dock" -> Icons.Filled.Dock
        "DocumentScanner" -> Icons.Filled.DocumentScanner
        "Domain" -> Icons.Filled.Domain
        "DomainAdd" -> Icons.Filled.DomainAdd
        "DomainDisabled" -> Icons.Filled.DomainDisabled
        "DomainVerification" -> Icons.Filled.DomainVerification
        "Done" -> Icons.Filled.Done
        "DoneAll" -> Icons.Filled.DoneAll
        "DoneOutline" -> Icons.Filled.DoneOutline
        "DonutLarge" -> Icons.Filled.DonutLarge
        "DonutSmall" -> Icons.Filled.DonutSmall
        "DoorBack" -> Icons.Filled.DoorBack
        "DoorFront" -> Icons.Filled.DoorFront
        "DoorSliding" -> Icons.Filled.DoorSliding
        "Doorbell" -> Icons.Filled.Doorbell
        "DoubleArrow" -> Icons.Filled.DoubleArrow
        "DownhillSkiing" -> Icons.Filled.DownhillSkiing
        "Download" -> Icons.Filled.Download
        "DownloadDone" -> Icons.Filled.DownloadDone
        "DownloadForOffline" -> Icons.Filled.DownloadForOffline
        "Downloading" -> Icons.Filled.Downloading
        "Drafts" -> Icons.Filled.Drafts
        "DragHandle" -> Icons.Filled.DragHandle
        "DragIndicator" -> Icons.Filled.DragIndicator
        "Draw" -> Icons.Filled.Draw
        "DriveEta" -> Icons.Filled.DriveEta
        "DriveFileMove" -> Icons.Filled.DriveFileMove
        "DriveFileMoveRtl" -> Icons.Filled.DriveFileMoveRtl
        "DriveFileRenameOutline" -> Icons.Filled.DriveFileRenameOutline
        "DriveFolderUpload" -> Icons.Filled.DriveFolderUpload
        "Dry" -> Icons.Filled.Dry
        "DryCleaning" -> Icons.Filled.DryCleaning
        "Duo" -> Icons.Filled.Duo
        "Dvr" -> Icons.Filled.Dvr
        "DynamicFeed" -> Icons.Filled.DynamicFeed
        "DynamicForm" -> Icons.Filled.DynamicForm
        else -> Icons.Filled.Category
    }

    private fun iconE(key: String): ImageVector = when (key) {
        "EMobiledata" -> Icons.Filled.EMobiledata
        "Earbuds" -> Icons.Filled.Earbuds
        "EarbudsBattery" -> Icons.Filled.EarbudsBattery
        "East" -> Icons.Filled.East
        "Eco" -> Icons.Filled.Eco
        "EdgesensorHigh" -> Icons.Filled.EdgesensorHigh
        "EdgesensorLow" -> Icons.Filled.EdgesensorLow
        "Edit" -> Icons.Filled.Edit
        "EditAttributes" -> Icons.Filled.EditAttributes
        "EditCalendar" -> Icons.Filled.EditCalendar
        "EditLocation" -> Icons.Filled.EditLocation
        "EditLocationAlt" -> Icons.Filled.EditLocationAlt
        "EditNote" -> Icons.Filled.EditNote
        "EditNotifications" -> Icons.Filled.EditNotifications
        "EditOff" -> Icons.Filled.EditOff
        "EditRoad" -> Icons.Filled.EditRoad
        "Egg" -> Icons.Filled.Egg
        "EggAlt" -> Icons.Filled.EggAlt
        "Eject" -> Icons.Filled.Eject
        "Elderly" -> Icons.Filled.Elderly
        "ElderlyWoman" -> Icons.Filled.ElderlyWoman
        "ElectricBike" -> Icons.Filled.ElectricBike
        "ElectricBolt" -> Icons.Filled.ElectricBolt
        "ElectricCar" -> Icons.Filled.ElectricCar
        "ElectricMeter" -> Icons.Filled.ElectricMeter
        "ElectricMoped" -> Icons.Filled.ElectricMoped
        "ElectricRickshaw" -> Icons.Filled.ElectricRickshaw
        "ElectricScooter" -> Icons.Filled.ElectricScooter
        "ElectricalServices" -> Icons.Filled.ElectricalServices
        "Elevator" -> Icons.Filled.Elevator
        "Email" -> Icons.Filled.Email
        "Emergency" -> Icons.Filled.Emergency
        "EmergencyRecording" -> Icons.Filled.EmergencyRecording
        "EmergencyShare" -> Icons.Filled.EmergencyShare
        "EmojiEmotions" -> Icons.Filled.EmojiEmotions
        "EmojiEvents" -> Icons.Filled.EmojiEvents
        "EmojiFlags" -> Icons.Filled.EmojiFlags
        "EmojiFoodBeverage" -> Icons.Filled.EmojiFoodBeverage
        "EmojiNature" -> Icons.Filled.EmojiNature
        "EmojiObjects" -> Icons.Filled.EmojiObjects
        "EmojiPeople" -> Icons.Filled.EmojiPeople
        "EmojiSymbols" -> Icons.Filled.EmojiSymbols
        "EmojiTransportation" -> Icons.Filled.EmojiTransportation
        "EnergySavingsLeaf" -> Icons.Filled.EnergySavingsLeaf
        "Engineering" -> Icons.Filled.Engineering
        "EnhancedEncryption" -> Icons.Filled.EnhancedEncryption
        "Equalizer" -> Icons.Filled.Equalizer
        "Error" -> Icons.Filled.Error
        "ErrorOutline" -> Icons.Filled.ErrorOutline
        "Escalator" -> Icons.Filled.Escalator
        "EscalatorWarning" -> Icons.Filled.EscalatorWarning
        "Euro" -> Icons.Filled.Euro
        "EuroSymbol" -> Icons.Filled.EuroSymbol
        "EvStation" -> Icons.Filled.EvStation
        "Event" -> Icons.Filled.Event
        "EventAvailable" -> Icons.Filled.EventAvailable
        "EventBusy" -> Icons.Filled.EventBusy
        "EventNote" -> Icons.Filled.EventNote
        "EventRepeat" -> Icons.Filled.EventRepeat
        "EventSeat" -> Icons.Filled.EventSeat
        "ExitToApp" -> Icons.Filled.ExitToApp
        "Expand" -> Icons.Filled.Expand
        "ExpandCircleDown" -> Icons.Filled.ExpandCircleDown
        "ExpandLess" -> Icons.Filled.ExpandLess
        "ExpandMore" -> Icons.Filled.ExpandMore
        "Explicit" -> Icons.Filled.Explicit
        "Explore" -> Icons.Filled.Explore
        "ExploreOff" -> Icons.Filled.ExploreOff
        "Exposure" -> Icons.Filled.Exposure
        "ExposureNeg1" -> Icons.Filled.ExposureNeg1
        "ExposureNeg2" -> Icons.Filled.ExposureNeg2
        "ExposurePlus1" -> Icons.Filled.ExposurePlus1
        "ExposurePlus2" -> Icons.Filled.ExposurePlus2
        "ExposureZero" -> Icons.Filled.ExposureZero
        "Extension" -> Icons.Filled.Extension
        "ExtensionOff" -> Icons.Filled.ExtensionOff
        else -> Icons.Filled.Category
    }

    private fun iconF(key: String): ImageVector = when (key) {
        "Face" -> Icons.Filled.Face
        "Face2" -> Icons.Filled.Face2
        "Face3" -> Icons.Filled.Face3
        "Face4" -> Icons.Filled.Face4
        "Face5" -> Icons.Filled.Face5
        "Face6" -> Icons.Filled.Face6
        "FaceRetouchingNatural" -> Icons.Filled.FaceRetouchingNatural
        "FaceRetouchingOff" -> Icons.Filled.FaceRetouchingOff
        "Facebook" -> Icons.Filled.Facebook
        "FactCheck" -> Icons.Filled.FactCheck
        "Factory" -> Icons.Filled.Factory
        "FamilyRestroom" -> Icons.Filled.FamilyRestroom
        "FastForward" -> Icons.Filled.FastForward
        "FastRewind" -> Icons.Filled.FastRewind
        "Fastfood" -> Icons.Filled.Fastfood
        "Favorite" -> Icons.Filled.Favorite
        "FavoriteBorder" -> Icons.Filled.FavoriteBorder
        "Fax" -> Icons.Filled.Fax
        "FeaturedPlayList" -> Icons.Filled.FeaturedPlayList
        "FeaturedVideo" -> Icons.Filled.FeaturedVideo
        "Feed" -> Icons.Filled.Feed
        "Feedback" -> Icons.Filled.Feedback
        "Female" -> Icons.Filled.Female
        "Fence" -> Icons.Filled.Fence
        "Festival" -> Icons.Filled.Festival
        "FiberDvr" -> Icons.Filled.FiberDvr
        "FiberManualRecord" -> Icons.Filled.FiberManualRecord
        "FiberNew" -> Icons.Filled.FiberNew
        "FiberPin" -> Icons.Filled.FiberPin
        "FiberSmartRecord" -> Icons.Filled.FiberSmartRecord
        "FileCopy" -> Icons.Filled.FileCopy
        "FileDownload" -> Icons.Filled.FileDownload
        "FileDownloadDone" -> Icons.Filled.FileDownloadDone
        "FileDownloadOff" -> Icons.Filled.FileDownloadOff
        "FileOpen" -> Icons.Filled.FileOpen
        "FilePresent" -> Icons.Filled.FilePresent
        "FileUpload" -> Icons.Filled.FileUpload
        "Filter" -> Icons.Filled.Filter
        "Filter1" -> Icons.Filled.Filter1
        "Filter2" -> Icons.Filled.Filter2
        "Filter3" -> Icons.Filled.Filter3
        "Filter4" -> Icons.Filled.Filter4
        "Filter5" -> Icons.Filled.Filter5
        "Filter6" -> Icons.Filled.Filter6
        "Filter7" -> Icons.Filled.Filter7
        "Filter8" -> Icons.Filled.Filter8
        "Filter9" -> Icons.Filled.Filter9
        "Filter9Plus" -> Icons.Filled.Filter9Plus
        "FilterAlt" -> Icons.Filled.FilterAlt
        "FilterAltOff" -> Icons.Filled.FilterAltOff
        "FilterBAndW" -> Icons.Filled.FilterBAndW
        "FilterCenterFocus" -> Icons.Filled.FilterCenterFocus
        "FilterDrama" -> Icons.Filled.FilterDrama
        "FilterFrames" -> Icons.Filled.FilterFrames
        "FilterHdr" -> Icons.Filled.FilterHdr
        "FilterList" -> Icons.Filled.FilterList
        "FilterListOff" -> Icons.Filled.FilterListOff
        "FilterNone" -> Icons.Filled.FilterNone
        "FilterTiltShift" -> Icons.Filled.FilterTiltShift
        "FilterVintage" -> Icons.Filled.FilterVintage
        "FindInPage" -> Icons.Filled.FindInPage
        "FindReplace" -> Icons.Filled.FindReplace
        "Fingerprint" -> Icons.Filled.Fingerprint
        "FireExtinguisher" -> Icons.Filled.FireExtinguisher
        "FireHydrantAlt" -> Icons.Filled.FireHydrantAlt
        "FireTruck" -> Icons.Filled.FireTruck
        "Fireplace" -> Icons.Filled.Fireplace
        "FirstPage" -> Icons.Filled.FirstPage
        "FitScreen" -> Icons.Filled.FitScreen
        "Fitbit" -> Icons.Filled.Fitbit
        "FitnessCenter" -> Icons.Filled.FitnessCenter
        "Flag" -> Icons.Filled.Flag
        "FlagCircle" -> Icons.Filled.FlagCircle
        "Flaky" -> Icons.Filled.Flaky
        "Flare" -> Icons.Filled.Flare
        "FlashAuto" -> Icons.Filled.FlashAuto
        "FlashOff" -> Icons.Filled.FlashOff
        "FlashOn" -> Icons.Filled.FlashOn
        "FlashlightOff" -> Icons.Filled.FlashlightOff
        "FlashlightOn" -> Icons.Filled.FlashlightOn
        "Flatware" -> Icons.Filled.Flatware
        "Flight" -> Icons.Filled.Flight
        "FlightClass" -> Icons.Filled.FlightClass
        "FlightLand" -> Icons.Filled.FlightLand
        "FlightTakeoff" -> Icons.Filled.FlightTakeoff
        "Flip" -> Icons.Filled.Flip
        "FlipCameraAndroid" -> Icons.Filled.FlipCameraAndroid
        "FlipCameraIos" -> Icons.Filled.FlipCameraIos
        "FlipToBack" -> Icons.Filled.FlipToBack
        "FlipToFront" -> Icons.Filled.FlipToFront
        "Flood" -> Icons.Filled.Flood
        "Flourescent" -> Icons.Filled.Flourescent
        "Fluorescent" -> Icons.Filled.Fluorescent
        "FlutterDash" -> Icons.Filled.FlutterDash
        "FmdBad" -> Icons.Filled.FmdBad
        "FmdGood" -> Icons.Filled.FmdGood
        "Folder" -> Icons.Filled.Folder
        "FolderCopy" -> Icons.Filled.FolderCopy
        "FolderDelete" -> Icons.Filled.FolderDelete
        "FolderOff" -> Icons.Filled.FolderOff
        "FolderOpen" -> Icons.Filled.FolderOpen
        "FolderShared" -> Icons.Filled.FolderShared
        "FolderSpecial" -> Icons.Filled.FolderSpecial
        "FolderZip" -> Icons.Filled.FolderZip
        "FollowTheSigns" -> Icons.Filled.FollowTheSigns
        "FontDownload" -> Icons.Filled.FontDownload
        "FontDownloadOff" -> Icons.Filled.FontDownloadOff
        "FoodBank" -> Icons.Filled.FoodBank
        "Forest" -> Icons.Filled.Forest
        "ForkLeft" -> Icons.Filled.ForkLeft
        "ForkRight" -> Icons.Filled.ForkRight
        "FormatAlignCenter" -> Icons.Filled.FormatAlignCenter
        "FormatAlignJustify" -> Icons.Filled.FormatAlignJustify
        "FormatAlignLeft" -> Icons.Filled.FormatAlignLeft
        "FormatAlignRight" -> Icons.Filled.FormatAlignRight
        "FormatBold" -> Icons.Filled.FormatBold
        "FormatClear" -> Icons.Filled.FormatClear
        "FormatColorFill" -> Icons.Filled.FormatColorFill
        "FormatColorReset" -> Icons.Filled.FormatColorReset
        "FormatColorText" -> Icons.Filled.FormatColorText
        "FormatIndentDecrease" -> Icons.Filled.FormatIndentDecrease
        "FormatIndentIncrease" -> Icons.Filled.FormatIndentIncrease
        "FormatItalic" -> Icons.Filled.FormatItalic
        "FormatLineSpacing" -> Icons.Filled.FormatLineSpacing
        "FormatListBulleted" -> Icons.Filled.FormatListBulleted
        "FormatListNumbered" -> Icons.Filled.FormatListNumbered
        "FormatListNumberedRtl" -> Icons.Filled.FormatListNumberedRtl
        "FormatOverline" -> Icons.Filled.FormatOverline
        "FormatPaint" -> Icons.Filled.FormatPaint
        "FormatQuote" -> Icons.Filled.FormatQuote
        "FormatShapes" -> Icons.Filled.FormatShapes
        "FormatSize" -> Icons.Filled.FormatSize
        "FormatStrikethrough" -> Icons.Filled.FormatStrikethrough
        "FormatTextdirectionLToR" -> Icons.Filled.FormatTextdirectionLToR
        "FormatTextdirectionRToL" -> Icons.Filled.FormatTextdirectionRToL
        "FormatUnderlined" -> Icons.Filled.FormatUnderlined
        "Fort" -> Icons.Filled.Fort
        "Forum" -> Icons.Filled.Forum
        "Forward" -> Icons.Filled.Forward
        "Forward10" -> Icons.Filled.Forward10
        "Forward30" -> Icons.Filled.Forward30
        "Forward5" -> Icons.Filled.Forward5
        "ForwardToInbox" -> Icons.Filled.ForwardToInbox
        "Foundation" -> Icons.Filled.Foundation
        "FreeBreakfast" -> Icons.Filled.FreeBreakfast
        "FreeCancellation" -> Icons.Filled.FreeCancellation
        "FrontHand" -> Icons.Filled.FrontHand
        "Fullscreen" -> Icons.Filled.Fullscreen
        "FullscreenExit" -> Icons.Filled.FullscreenExit
        "Functions" -> Icons.Filled.Functions
        else -> Icons.Filled.Category
    }

    private fun iconG(key: String): ImageVector = when (key) {
        "GMobiledata" -> Icons.Filled.GMobiledata
        "GTranslate" -> Icons.Filled.GTranslate
        "Gamepad" -> Icons.Filled.Gamepad
        "Games" -> Icons.Filled.Games
        "Garage" -> Icons.Filled.Garage
        "GasMeter" -> Icons.Filled.GasMeter
        "Gavel" -> Icons.Filled.Gavel
        "GeneratingTokens" -> Icons.Filled.GeneratingTokens
        "Gesture" -> Icons.Filled.Gesture
        "GetApp" -> Icons.Filled.GetApp
        "Gif" -> Icons.Filled.Gif
        "GifBox" -> Icons.Filled.GifBox
        "Girl" -> Icons.Filled.Girl
        "Gite" -> Icons.Filled.Gite
        "GolfCourse" -> Icons.Filled.GolfCourse
        "GppBad" -> Icons.Filled.GppBad
        "GppGood" -> Icons.Filled.GppGood
        "GppMaybe" -> Icons.Filled.GppMaybe
        "GpsFixed" -> Icons.Filled.GpsFixed
        "GpsNotFixed" -> Icons.Filled.GpsNotFixed
        "GpsOff" -> Icons.Filled.GpsOff
        "Grade" -> Icons.Filled.Grade
        "Gradient" -> Icons.Filled.Gradient
        "Grading" -> Icons.Filled.Grading
        "Grain" -> Icons.Filled.Grain
        "GraphicEq" -> Icons.Filled.GraphicEq
        "Grass" -> Icons.Filled.Grass
        "Grid3x3" -> Icons.Filled.Grid3x3
        "Grid4x4" -> Icons.Filled.Grid4x4
        "GridGoldenratio" -> Icons.Filled.GridGoldenratio
        "GridOff" -> Icons.Filled.GridOff
        "GridOn" -> Icons.Filled.GridOn
        "GridView" -> Icons.Filled.GridView
        "Group" -> Icons.Filled.Group
        "GroupAdd" -> Icons.Filled.GroupAdd
        "GroupOff" -> Icons.Filled.GroupOff
        "GroupRemove" -> Icons.Filled.GroupRemove
        "GroupWork" -> Icons.Filled.GroupWork
        "Groups" -> Icons.Filled.Groups
        "Groups2" -> Icons.Filled.Groups2
        "Groups3" -> Icons.Filled.Groups3
        else -> Icons.Filled.Category
    }

    private fun iconH(key: String): ImageVector = when (key) {
        "HMobiledata" -> Icons.Filled.HMobiledata
        "HPlusMobiledata" -> Icons.Filled.HPlusMobiledata
        "Hail" -> Icons.Filled.Hail
        "Handshake" -> Icons.Filled.Handshake
        "Handyman" -> Icons.Filled.Handyman
        "Hardware" -> Icons.Filled.Hardware
        "Hd" -> Icons.Filled.Hd
        "HdrAuto" -> Icons.Filled.HdrAuto
        "HdrAutoSelect" -> Icons.Filled.HdrAutoSelect
        "HdrEnhancedSelect" -> Icons.Filled.HdrEnhancedSelect
        "HdrOff" -> Icons.Filled.HdrOff
        "HdrOffSelect" -> Icons.Filled.HdrOffSelect
        "HdrOn" -> Icons.Filled.HdrOn
        "HdrOnSelect" -> Icons.Filled.HdrOnSelect
        "HdrPlus" -> Icons.Filled.HdrPlus
        "HdrStrong" -> Icons.Filled.HdrStrong
        "HdrWeak" -> Icons.Filled.HdrWeak
        "Headphones" -> Icons.Filled.Headphones
        "HeadphonesBattery" -> Icons.Filled.HeadphonesBattery
        "Headset" -> Icons.Filled.Headset
        "HeadsetMic" -> Icons.Filled.HeadsetMic
        "HeadsetOff" -> Icons.Filled.HeadsetOff
        "Healing" -> Icons.Filled.Healing
        "HealthAndSafety" -> Icons.Filled.HealthAndSafety
        "Hearing" -> Icons.Filled.Hearing
        "HearingDisabled" -> Icons.Filled.HearingDisabled
        "HeartBroken" -> Icons.Filled.HeartBroken
        "HeatPump" -> Icons.Filled.HeatPump
        "Height" -> Icons.Filled.Height
        "Help" -> Icons.Filled.Help
        "HelpCenter" -> Icons.Filled.HelpCenter
        "HelpOutline" -> Icons.Filled.HelpOutline
        "Hevc" -> Icons.Filled.Hevc
        "Hexagon" -> Icons.Filled.Hexagon
        "HideImage" -> Icons.Filled.HideImage
        "HideSource" -> Icons.Filled.HideSource
        "HighQuality" -> Icons.Filled.HighQuality
        "Highlight" -> Icons.Filled.Highlight
        "HighlightAlt" -> Icons.Filled.HighlightAlt
        "HighlightOff" -> Icons.Filled.HighlightOff
        "Hiking" -> Icons.Filled.Hiking
        "History" -> Icons.Filled.History
        "HistoryEdu" -> Icons.Filled.HistoryEdu
        "HistoryToggleOff" -> Icons.Filled.HistoryToggleOff
        "Hive" -> Icons.Filled.Hive
        "Hls" -> Icons.Filled.Hls
        "HlsOff" -> Icons.Filled.HlsOff
        "HolidayVillage" -> Icons.Filled.HolidayVillage
        "Home" -> Icons.Filled.Home
        "HomeMax" -> Icons.Filled.HomeMax
        "HomeMini" -> Icons.Filled.HomeMini
        "HomeRepairService" -> Icons.Filled.HomeRepairService
        "HomeWork" -> Icons.Filled.HomeWork
        "HorizontalDistribute" -> Icons.Filled.HorizontalDistribute
        "HorizontalRule" -> Icons.Filled.HorizontalRule
        "HorizontalSplit" -> Icons.Filled.HorizontalSplit
        "HotTub" -> Icons.Filled.HotTub
        "Hotel" -> Icons.Filled.Hotel
        "HotelClass" -> Icons.Filled.HotelClass
        "HourglassBottom" -> Icons.Filled.HourglassBottom
        "HourglassDisabled" -> Icons.Filled.HourglassDisabled
        "HourglassEmpty" -> Icons.Filled.HourglassEmpty
        "HourglassFull" -> Icons.Filled.HourglassFull
        "HourglassTop" -> Icons.Filled.HourglassTop
        "House" -> Icons.Filled.House
        "HouseSiding" -> Icons.Filled.HouseSiding
        "Houseboat" -> Icons.Filled.Houseboat
        "HowToReg" -> Icons.Filled.HowToReg
        "HowToVote" -> Icons.Filled.HowToVote
        "Html" -> Icons.Filled.Html
        "Http" -> Icons.Filled.Http
        "Https" -> Icons.Filled.Https
        "Hub" -> Icons.Filled.Hub
        "Hvac" -> Icons.Filled.Hvac
        else -> Icons.Filled.Category
    }

    private fun iconI(key: String): ImageVector = when (key) {
        "IceSkating" -> Icons.Filled.IceSkating
        "Icecream" -> Icons.Filled.Icecream
        "Image" -> Icons.Filled.Image
        "ImageAspectRatio" -> Icons.Filled.ImageAspectRatio
        "ImageNotSupported" -> Icons.Filled.ImageNotSupported
        "ImageSearch" -> Icons.Filled.ImageSearch
        "ImagesearchRoller" -> Icons.Filled.ImagesearchRoller
        "ImportContacts" -> Icons.Filled.ImportContacts
        "ImportExport" -> Icons.Filled.ImportExport
        "ImportantDevices" -> Icons.Filled.ImportantDevices
        "Inbox" -> Icons.Filled.Inbox
        "IncompleteCircle" -> Icons.Filled.IncompleteCircle
        "IndeterminateCheckBox" -> Icons.Filled.IndeterminateCheckBox
        "Info" -> Icons.Filled.Info
        "Input" -> Icons.Filled.Input
        "InsertChart" -> Icons.Filled.InsertChart
        "InsertChartOutlined" -> Icons.Filled.InsertChartOutlined
        "InsertComment" -> Icons.Filled.InsertComment
        "InsertDriveFile" -> Icons.Filled.InsertDriveFile
        "InsertEmoticon" -> Icons.Filled.InsertEmoticon
        "InsertInvitation" -> Icons.Filled.InsertInvitation
        "InsertLink" -> Icons.Filled.InsertLink
        "InsertPageBreak" -> Icons.Filled.InsertPageBreak
        "InsertPhoto" -> Icons.Filled.InsertPhoto
        "Insights" -> Icons.Filled.Insights
        "InstallDesktop" -> Icons.Filled.InstallDesktop
        "InstallMobile" -> Icons.Filled.InstallMobile
        "IntegrationInstructions" -> Icons.Filled.IntegrationInstructions
        "Interests" -> Icons.Filled.Interests
        "InterpreterMode" -> Icons.Filled.InterpreterMode
        "Inventory" -> Icons.Filled.Inventory
        "Inventory2" -> Icons.Filled.Inventory2
        "InvertColors" -> Icons.Filled.InvertColors
        "InvertColorsOff" -> Icons.Filled.InvertColorsOff
        "IosShare" -> Icons.Filled.IosShare
        "Iron" -> Icons.Filled.Iron
        "Iso" -> Icons.Filled.Iso
        else -> Icons.Filled.Category
    }

    private fun iconJ(key: String): ImageVector = when (key) {
        "Javascript" -> Icons.Filled.Javascript
        "JoinFull" -> Icons.Filled.JoinFull
        "JoinInner" -> Icons.Filled.JoinInner
        "JoinLeft" -> Icons.Filled.JoinLeft
        "JoinRight" -> Icons.Filled.JoinRight
        else -> Icons.Filled.Category
    }

    private fun iconK(key: String): ImageVector = when (key) {
        "Kayaking" -> Icons.Filled.Kayaking
        "KebabDining" -> Icons.Filled.KebabDining
        "Key" -> Icons.Filled.Key
        "KeyOff" -> Icons.Filled.KeyOff
        "Keyboard" -> Icons.Filled.Keyboard
        "KeyboardAlt" -> Icons.Filled.KeyboardAlt
        "KeyboardArrowDown" -> Icons.Filled.KeyboardArrowDown
        "KeyboardArrowLeft" -> Icons.Filled.KeyboardArrowLeft
        "KeyboardArrowRight" -> Icons.Filled.KeyboardArrowRight
        "KeyboardArrowUp" -> Icons.Filled.KeyboardArrowUp
        "KeyboardBackspace" -> Icons.Filled.KeyboardBackspace
        "KeyboardCapslock" -> Icons.Filled.KeyboardCapslock
        "KeyboardCommandKey" -> Icons.Filled.KeyboardCommandKey
        "KeyboardControlKey" -> Icons.Filled.KeyboardControlKey
        "KeyboardDoubleArrowDown" -> Icons.Filled.KeyboardDoubleArrowDown
        "KeyboardDoubleArrowLeft" -> Icons.Filled.KeyboardDoubleArrowLeft
        "KeyboardDoubleArrowRight" -> Icons.Filled.KeyboardDoubleArrowRight
        "KeyboardDoubleArrowUp" -> Icons.Filled.KeyboardDoubleArrowUp
        "KeyboardHide" -> Icons.Filled.KeyboardHide
        "KeyboardOptionKey" -> Icons.Filled.KeyboardOptionKey
        "KeyboardReturn" -> Icons.Filled.KeyboardReturn
        "KeyboardTab" -> Icons.Filled.KeyboardTab
        "KeyboardVoice" -> Icons.Filled.KeyboardVoice
        "KingBed" -> Icons.Filled.KingBed
        "Kitchen" -> Icons.Filled.Kitchen
        "Kitesurfing" -> Icons.Filled.Kitesurfing
        else -> Icons.Filled.Category
    }

    private fun iconL(key: String): ImageVector = when (key) {
        "Label" -> Icons.Filled.Label
        "LabelImportant" -> Icons.Filled.LabelImportant
        "LabelOff" -> Icons.Filled.LabelOff
        "Lan" -> Icons.Filled.Lan
        "Landscape" -> Icons.Filled.Landscape
        "Landslide" -> Icons.Filled.Landslide
        "Language" -> Icons.Filled.Language
        "Laptop" -> Icons.Filled.Laptop
        "LaptopChromebook" -> Icons.Filled.LaptopChromebook
        "LaptopMac" -> Icons.Filled.LaptopMac
        "LaptopWindows" -> Icons.Filled.LaptopWindows
        "LastPage" -> Icons.Filled.LastPage
        "Launch" -> Icons.Filled.Launch
        "Layers" -> Icons.Filled.Layers
        "LayersClear" -> Icons.Filled.LayersClear
        "Leaderboard" -> Icons.Filled.Leaderboard
        "LeakAdd" -> Icons.Filled.LeakAdd
        "LeakRemove" -> Icons.Filled.LeakRemove
        "LeaveBagsAtHome" -> Icons.Filled.LeaveBagsAtHome
        "LegendToggle" -> Icons.Filled.LegendToggle
        "Lens" -> Icons.Filled.Lens
        "LensBlur" -> Icons.Filled.LensBlur
        "LibraryAdd" -> Icons.Filled.LibraryAdd
        "LibraryAddCheck" -> Icons.Filled.LibraryAddCheck
        "LibraryBooks" -> Icons.Filled.LibraryBooks
        "LibraryMusic" -> Icons.Filled.LibraryMusic
        "Light" -> Icons.Filled.Light
        "LightMode" -> Icons.Filled.LightMode
        "Lightbulb" -> Icons.Filled.Lightbulb
        "LightbulbCircle" -> Icons.Filled.LightbulbCircle
        "LineAxis" -> Icons.Filled.LineAxis
        "LineStyle" -> Icons.Filled.LineStyle
        "LineWeight" -> Icons.Filled.LineWeight
        "LinearScale" -> Icons.Filled.LinearScale
        "Link" -> Icons.Filled.Link
        "LinkOff" -> Icons.Filled.LinkOff
        "LinkedCamera" -> Icons.Filled.LinkedCamera
        "Liquor" -> Icons.Filled.Liquor
        "List" -> Icons.Filled.List
        "ListAlt" -> Icons.Filled.ListAlt
        "LiveHelp" -> Icons.Filled.LiveHelp
        "LiveTv" -> Icons.Filled.LiveTv
        "Living" -> Icons.Filled.Living
        "LocalActivity" -> Icons.Filled.LocalActivity
        "LocalAirport" -> Icons.Filled.LocalAirport
        "LocalAtm" -> Icons.Filled.LocalAtm
        "LocalBar" -> Icons.Filled.LocalBar
        "LocalCafe" -> Icons.Filled.LocalCafe
        "LocalCarWash" -> Icons.Filled.LocalCarWash
        "LocalConvenienceStore" -> Icons.Filled.LocalConvenienceStore
        "LocalDining" -> Icons.Filled.LocalDining
        "LocalDrink" -> Icons.Filled.LocalDrink
        "LocalFireDepartment" -> Icons.Filled.LocalFireDepartment
        "LocalFlorist" -> Icons.Filled.LocalFlorist
        "LocalGasStation" -> Icons.Filled.LocalGasStation
        "LocalGroceryStore" -> Icons.Filled.LocalGroceryStore
        "LocalHospital" -> Icons.Filled.LocalHospital
        "LocalHotel" -> Icons.Filled.LocalHotel
        "LocalLaundryService" -> Icons.Filled.LocalLaundryService
        "LocalLibrary" -> Icons.Filled.LocalLibrary
        "LocalMall" -> Icons.Filled.LocalMall
        "LocalMovies" -> Icons.Filled.LocalMovies
        "LocalOffer" -> Icons.Filled.LocalOffer
        "LocalParking" -> Icons.Filled.LocalParking
        "LocalPharmacy" -> Icons.Filled.LocalPharmacy
        "LocalPhone" -> Icons.Filled.LocalPhone
        "LocalPizza" -> Icons.Filled.LocalPizza
        "LocalPlay" -> Icons.Filled.LocalPlay
        "LocalPolice" -> Icons.Filled.LocalPolice
        "LocalPostOffice" -> Icons.Filled.LocalPostOffice
        "LocalPrintshop" -> Icons.Filled.LocalPrintshop
        "LocalSee" -> Icons.Filled.LocalSee
        "LocalShipping" -> Icons.Filled.LocalShipping
        "LocalTaxi" -> Icons.Filled.LocalTaxi
        "LocationCity" -> Icons.Filled.LocationCity
        "LocationDisabled" -> Icons.Filled.LocationDisabled
        "LocationOff" -> Icons.Filled.LocationOff
        "LocationOn" -> Icons.Filled.LocationOn
        "LocationSearching" -> Icons.Filled.LocationSearching
        "Lock" -> Icons.Filled.Lock
        "LockClock" -> Icons.Filled.LockClock
        "LockOpen" -> Icons.Filled.LockOpen
        "LockPerson" -> Icons.Filled.LockPerson
        "LockReset" -> Icons.Filled.LockReset
        "Login" -> Icons.Filled.Login
        "LogoDev" -> Icons.Filled.LogoDev
        "Logout" -> Icons.Filled.Logout
        "Looks" -> Icons.Filled.Looks
        "Looks3" -> Icons.Filled.Looks3
        "Looks4" -> Icons.Filled.Looks4
        "Looks5" -> Icons.Filled.Looks5
        "Looks6" -> Icons.Filled.Looks6
        "LooksOne" -> Icons.Filled.LooksOne
        "LooksTwo" -> Icons.Filled.LooksTwo
        "Loop" -> Icons.Filled.Loop
        "Loupe" -> Icons.Filled.Loupe
        "LowPriority" -> Icons.Filled.LowPriority
        "Loyalty" -> Icons.Filled.Loyalty
        "LteMobiledata" -> Icons.Filled.LteMobiledata
        "LtePlusMobiledata" -> Icons.Filled.LtePlusMobiledata
        "Luggage" -> Icons.Filled.Luggage
        "LunchDining" -> Icons.Filled.LunchDining
        "Lyrics" -> Icons.Filled.Lyrics
        else -> Icons.Filled.Category
    }

    private fun iconM(key: String): ImageVector = when (key) {
        "MacroOff" -> Icons.Filled.MacroOff
        "Mail" -> Icons.Filled.Mail
        "MailLock" -> Icons.Filled.MailLock
        "MailOutline" -> Icons.Filled.MailOutline
        "Male" -> Icons.Filled.Male
        "Man" -> Icons.Filled.Man
        "Man2" -> Icons.Filled.Man2
        "Man3" -> Icons.Filled.Man3
        "Man4" -> Icons.Filled.Man4
        "ManageAccounts" -> Icons.Filled.ManageAccounts
        "ManageHistory" -> Icons.Filled.ManageHistory
        "ManageSearch" -> Icons.Filled.ManageSearch
        "Map" -> Icons.Filled.Map
        "MapsHomeWork" -> Icons.Filled.MapsHomeWork
        "MapsUgc" -> Icons.Filled.MapsUgc
        "Margin" -> Icons.Filled.Margin
        "MarkAsUnread" -> Icons.Filled.MarkAsUnread
        "MarkChatRead" -> Icons.Filled.MarkChatRead
        "MarkChatUnread" -> Icons.Filled.MarkChatUnread
        "MarkEmailRead" -> Icons.Filled.MarkEmailRead
        "MarkEmailUnread" -> Icons.Filled.MarkEmailUnread
        "MarkUnreadChatAlt" -> Icons.Filled.MarkUnreadChatAlt
        "Markunread" -> Icons.Filled.Markunread
        "MarkunreadMailbox" -> Icons.Filled.MarkunreadMailbox
        "Masks" -> Icons.Filled.Masks
        "Maximize" -> Icons.Filled.Maximize
        "MediaBluetoothOff" -> Icons.Filled.MediaBluetoothOff
        "MediaBluetoothOn" -> Icons.Filled.MediaBluetoothOn
        "Mediation" -> Icons.Filled.Mediation
        "MedicalInformation" -> Icons.Filled.MedicalInformation
        "MedicalServices" -> Icons.Filled.MedicalServices
        "Medication" -> Icons.Filled.Medication
        "MeetingRoom" -> Icons.Filled.MeetingRoom
        "Memory" -> Icons.Filled.Memory
        "Menu" -> Icons.Filled.Menu
        "MenuBook" -> Icons.Filled.MenuBook
        "MenuOpen" -> Icons.Filled.MenuOpen
        "Merge" -> Icons.Filled.Merge
        "MergeType" -> Icons.Filled.MergeType
        "Message" -> Icons.Filled.Message
        "Mic" -> Icons.Filled.Mic
        "MicExternalOff" -> Icons.Filled.MicExternalOff
        "MicExternalOn" -> Icons.Filled.MicExternalOn
        "MicNone" -> Icons.Filled.MicNone
        "MicOff" -> Icons.Filled.MicOff
        "Microwave" -> Icons.Filled.Microwave
        "MilitaryTech" -> Icons.Filled.MilitaryTech
        "Minimize" -> Icons.Filled.Minimize
        "MinorCrash" -> Icons.Filled.MinorCrash
        "MiscellaneousServices" -> Icons.Filled.MiscellaneousServices
        "MissedVideoCall" -> Icons.Filled.MissedVideoCall
        "Mms" -> Icons.Filled.Mms
        "MobileFriendly" -> Icons.Filled.MobileFriendly
        "MobileOff" -> Icons.Filled.MobileOff
        "MobileScreenShare" -> Icons.Filled.MobileScreenShare
        "MobiledataOff" -> Icons.Filled.MobiledataOff
        "Mode" -> Icons.Filled.Mode
        "ModeComment" -> Icons.Filled.ModeComment
        "ModeEdit" -> Icons.Filled.ModeEdit
        "ModeEditOutline" -> Icons.Filled.ModeEditOutline
        "ModeFanOff" -> Icons.Filled.ModeFanOff
        "ModeNight" -> Icons.Filled.ModeNight
        "ModeOfTravel" -> Icons.Filled.ModeOfTravel
        "ModeStandby" -> Icons.Filled.ModeStandby
        "ModelTraining" -> Icons.Filled.ModelTraining
        "MonetizationOn" -> Icons.Filled.MonetizationOn
        "Money" -> Icons.Filled.Money
        "MoneyOff" -> Icons.Filled.MoneyOff
        "MoneyOffCsred" -> Icons.Filled.MoneyOffCsred
        "Monitor" -> Icons.Filled.Monitor
        "MonitorHeart" -> Icons.Filled.MonitorHeart
        "MonitorWeight" -> Icons.Filled.MonitorWeight
        "MonochromePhotos" -> Icons.Filled.MonochromePhotos
        "Mood" -> Icons.Filled.Mood
        "MoodBad" -> Icons.Filled.MoodBad
        "Moped" -> Icons.Filled.Moped
        "More" -> Icons.Filled.More
        "MoreHoriz" -> Icons.Filled.MoreHoriz
        "MoreTime" -> Icons.Filled.MoreTime
        "MoreVert" -> Icons.Filled.MoreVert
        "Mosque" -> Icons.Filled.Mosque
        "MotionPhotosAuto" -> Icons.Filled.MotionPhotosAuto
        "MotionPhotosOff" -> Icons.Filled.MotionPhotosOff
        "MotionPhotosOn" -> Icons.Filled.MotionPhotosOn
        "MotionPhotosPause" -> Icons.Filled.MotionPhotosPause
        "MotionPhotosPaused" -> Icons.Filled.MotionPhotosPaused
        "Motorcycle" -> Icons.Filled.Motorcycle
        "Mouse" -> Icons.Filled.Mouse
        "MoveDown" -> Icons.Filled.MoveDown
        "MoveToInbox" -> Icons.Filled.MoveToInbox
        "MoveUp" -> Icons.Filled.MoveUp
        "Movie" -> Icons.Filled.Movie
        "MovieCreation" -> Icons.Filled.MovieCreation
        "MovieFilter" -> Icons.Filled.MovieFilter
        "Moving" -> Icons.Filled.Moving
        "Mp" -> Icons.Filled.Mp
        "MultilineChart" -> Icons.Filled.MultilineChart
        "MultipleStop" -> Icons.Filled.MultipleStop
        "Museum" -> Icons.Filled.Museum
        "MusicNote" -> Icons.Filled.MusicNote
        "MusicOff" -> Icons.Filled.MusicOff
        "MusicVideo" -> Icons.Filled.MusicVideo
        "MyLocation" -> Icons.Filled.MyLocation
        else -> Icons.Filled.Category
    }

    private fun iconN(key: String): ImageVector = when (key) {
        "Nat" -> Icons.Filled.Nat
        "Nature" -> Icons.Filled.Nature
        "NaturePeople" -> Icons.Filled.NaturePeople
        "NavigateBefore" -> Icons.Filled.NavigateBefore
        "NavigateNext" -> Icons.Filled.NavigateNext
        "Navigation" -> Icons.Filled.Navigation
        "NearMe" -> Icons.Filled.NearMe
        "NearMeDisabled" -> Icons.Filled.NearMeDisabled
        "NearbyError" -> Icons.Filled.NearbyError
        "NearbyOff" -> Icons.Filled.NearbyOff
        "NestCamWiredStand" -> Icons.Filled.NestCamWiredStand
        "NetworkCell" -> Icons.Filled.NetworkCell
        "NetworkCheck" -> Icons.Filled.NetworkCheck
        "NetworkLocked" -> Icons.Filled.NetworkLocked
        "NetworkPing" -> Icons.Filled.NetworkPing
        "NetworkWifi" -> Icons.Filled.NetworkWifi
        "NetworkWifi1Bar" -> Icons.Filled.NetworkWifi1Bar
        "NetworkWifi2Bar" -> Icons.Filled.NetworkWifi2Bar
        "NetworkWifi3Bar" -> Icons.Filled.NetworkWifi3Bar
        "NewLabel" -> Icons.Filled.NewLabel
        "NewReleases" -> Icons.Filled.NewReleases
        "Newspaper" -> Icons.Filled.Newspaper
        "NextPlan" -> Icons.Filled.NextPlan
        "NextWeek" -> Icons.Filled.NextWeek
        "Nfc" -> Icons.Filled.Nfc
        "NightShelter" -> Icons.Filled.NightShelter
        "Nightlife" -> Icons.Filled.Nightlife
        "Nightlight" -> Icons.Filled.Nightlight
        "NightlightRound" -> Icons.Filled.NightlightRound
        "NightsStay" -> Icons.Filled.NightsStay
        "NoAccounts" -> Icons.Filled.NoAccounts
        "NoAdultContent" -> Icons.Filled.NoAdultContent
        "NoBackpack" -> Icons.Filled.NoBackpack
        "NoCell" -> Icons.Filled.NoCell
        "NoCrash" -> Icons.Filled.NoCrash
        "NoDrinks" -> Icons.Filled.NoDrinks
        "NoEncryption" -> Icons.Filled.NoEncryption
        "NoEncryptionGmailerrorred" -> Icons.Filled.NoEncryptionGmailerrorred
        "NoFlash" -> Icons.Filled.NoFlash
        "NoFood" -> Icons.Filled.NoFood
        "NoLuggage" -> Icons.Filled.NoLuggage
        "NoMeals" -> Icons.Filled.NoMeals
        "NoMeetingRoom" -> Icons.Filled.NoMeetingRoom
        "NoPhotography" -> Icons.Filled.NoPhotography
        "NoSim" -> Icons.Filled.NoSim
        "NoStroller" -> Icons.Filled.NoStroller
        "NoTransfer" -> Icons.Filled.NoTransfer
        "NoiseAware" -> Icons.Filled.NoiseAware
        "NoiseControlOff" -> Icons.Filled.NoiseControlOff
        "NordicWalking" -> Icons.Filled.NordicWalking
        "North" -> Icons.Filled.North
        "NorthEast" -> Icons.Filled.NorthEast
        "NorthWest" -> Icons.Filled.NorthWest
        "NotAccessible" -> Icons.Filled.NotAccessible
        "NotInterested" -> Icons.Filled.NotInterested
        "NotListedLocation" -> Icons.Filled.NotListedLocation
        "NotStarted" -> Icons.Filled.NotStarted
        "Note" -> Icons.Filled.Note
        "NoteAdd" -> Icons.Filled.NoteAdd
        "NoteAlt" -> Icons.Filled.NoteAlt
        "Notes" -> Icons.Filled.Notes
        "NotificationAdd" -> Icons.Filled.NotificationAdd
        "NotificationImportant" -> Icons.Filled.NotificationImportant
        "Notifications" -> Icons.Filled.Notifications
        "NotificationsActive" -> Icons.Filled.NotificationsActive
        "NotificationsNone" -> Icons.Filled.NotificationsNone
        "NotificationsOff" -> Icons.Filled.NotificationsOff
        "NotificationsPaused" -> Icons.Filled.NotificationsPaused
        "Numbers" -> Icons.Filled.Numbers
        else -> Icons.Filled.Category
    }

    private fun iconO(key: String): ImageVector = when (key) {
        "OfflineBolt" -> Icons.Filled.OfflineBolt
        "OfflinePin" -> Icons.Filled.OfflinePin
        "OfflineShare" -> Icons.Filled.OfflineShare
        "OilBarrel" -> Icons.Filled.OilBarrel
        "OnDeviceTraining" -> Icons.Filled.OnDeviceTraining
        "OndemandVideo" -> Icons.Filled.OndemandVideo
        "OnlinePrediction" -> Icons.Filled.OnlinePrediction
        "Opacity" -> Icons.Filled.Opacity
        "OpenInBrowser" -> Icons.Filled.OpenInBrowser
        "OpenInFull" -> Icons.Filled.OpenInFull
        "OpenInNew" -> Icons.Filled.OpenInNew
        "OpenInNewOff" -> Icons.Filled.OpenInNewOff
        "OpenWith" -> Icons.Filled.OpenWith
        "OtherHouses" -> Icons.Filled.OtherHouses
        "Outbond" -> Icons.Filled.Outbond
        "Outbound" -> Icons.Filled.Outbound
        "Outbox" -> Icons.Filled.Outbox
        "OutdoorGrill" -> Icons.Filled.OutdoorGrill
        "Outlet" -> Icons.Filled.Outlet
        "OutlinedFlag" -> Icons.Filled.OutlinedFlag
        "Output" -> Icons.Filled.Output
        else -> Icons.Filled.Category
    }

    private fun iconP(key: String): ImageVector = when (key) {
        "Padding" -> Icons.Filled.Padding
        "Pages" -> Icons.Filled.Pages
        "Pageview" -> Icons.Filled.Pageview
        "Paid" -> Icons.Filled.Paid
        "Palette" -> Icons.Filled.Palette
        "PanTool" -> Icons.Filled.PanTool
        "PanToolAlt" -> Icons.Filled.PanToolAlt
        "Panorama" -> Icons.Filled.Panorama
        "PanoramaFishEye" -> Icons.Filled.PanoramaFishEye
        "PanoramaHorizontal" -> Icons.Filled.PanoramaHorizontal
        "PanoramaHorizontalSelect" -> Icons.Filled.PanoramaHorizontalSelect
        "PanoramaPhotosphere" -> Icons.Filled.PanoramaPhotosphere
        "PanoramaPhotosphereSelect" -> Icons.Filled.PanoramaPhotosphereSelect
        "PanoramaVertical" -> Icons.Filled.PanoramaVertical
        "PanoramaVerticalSelect" -> Icons.Filled.PanoramaVerticalSelect
        "PanoramaWideAngle" -> Icons.Filled.PanoramaWideAngle
        "PanoramaWideAngleSelect" -> Icons.Filled.PanoramaWideAngleSelect
        "Paragliding" -> Icons.Filled.Paragliding
        "Park" -> Icons.Filled.Park
        "PartyMode" -> Icons.Filled.PartyMode
        "Password" -> Icons.Filled.Password
        "Pattern" -> Icons.Filled.Pattern
        "Pause" -> Icons.Filled.Pause
        "PauseCircle" -> Icons.Filled.PauseCircle
        "PauseCircleFilled" -> Icons.Filled.PauseCircleFilled
        "PauseCircleOutline" -> Icons.Filled.PauseCircleOutline
        "PausePresentation" -> Icons.Filled.PausePresentation
        "Payment" -> Icons.Filled.Payment
        "Payments" -> Icons.Filled.Payments
        "PedalBike" -> Icons.Filled.PedalBike
        "Pending" -> Icons.Filled.Pending
        "PendingActions" -> Icons.Filled.PendingActions
        "Pentagon" -> Icons.Filled.Pentagon
        "People" -> Icons.Filled.People
        "PeopleAlt" -> Icons.Filled.PeopleAlt
        "PeopleOutline" -> Icons.Filled.PeopleOutline
        "Percent" -> Icons.Filled.Percent
        "PermCameraMic" -> Icons.Filled.PermCameraMic
        "PermContactCalendar" -> Icons.Filled.PermContactCalendar
        "PermDataSetting" -> Icons.Filled.PermDataSetting
        "PermDeviceInformation" -> Icons.Filled.PermDeviceInformation
        "PermIdentity" -> Icons.Filled.PermIdentity
        "PermMedia" -> Icons.Filled.PermMedia
        "PermPhoneMsg" -> Icons.Filled.PermPhoneMsg
        "PermScanWifi" -> Icons.Filled.PermScanWifi
        "Person" -> Icons.Filled.Person
        "Person2" -> Icons.Filled.Person2
        "Person3" -> Icons.Filled.Person3
        "Person4" -> Icons.Filled.Person4
        "PersonAdd" -> Icons.Filled.PersonAdd
        "PersonAddAlt" -> Icons.Filled.PersonAddAlt
        "PersonAddAlt1" -> Icons.Filled.PersonAddAlt1
        "PersonAddDisabled" -> Icons.Filled.PersonAddDisabled
        "PersonOff" -> Icons.Filled.PersonOff
        "PersonOutline" -> Icons.Filled.PersonOutline
        "PersonPin" -> Icons.Filled.PersonPin
        "PersonPinCircle" -> Icons.Filled.PersonPinCircle
        "PersonRemove" -> Icons.Filled.PersonRemove
        "PersonRemoveAlt1" -> Icons.Filled.PersonRemoveAlt1
        "PersonSearch" -> Icons.Filled.PersonSearch
        "PersonalInjury" -> Icons.Filled.PersonalInjury
        "PersonalVideo" -> Icons.Filled.PersonalVideo
        "PestControl" -> Icons.Filled.PestControl
        "PestControlRodent" -> Icons.Filled.PestControlRodent
        "Pets" -> Icons.Filled.Pets
        "Phishing" -> Icons.Filled.Phishing
        "Phone" -> Icons.Filled.Phone
        "PhoneAndroid" -> Icons.Filled.PhoneAndroid
        "PhoneBluetoothSpeaker" -> Icons.Filled.PhoneBluetoothSpeaker
        "PhoneCallback" -> Icons.Filled.PhoneCallback
        "PhoneDisabled" -> Icons.Filled.PhoneDisabled
        "PhoneEnabled" -> Icons.Filled.PhoneEnabled
        "PhoneForwarded" -> Icons.Filled.PhoneForwarded
        "PhoneInTalk" -> Icons.Filled.PhoneInTalk
        "PhoneIphone" -> Icons.Filled.PhoneIphone
        "PhoneLocked" -> Icons.Filled.PhoneLocked
        "PhoneMissed" -> Icons.Filled.PhoneMissed
        "PhonePaused" -> Icons.Filled.PhonePaused
        "Phonelink" -> Icons.Filled.Phonelink
        "PhonelinkErase" -> Icons.Filled.PhonelinkErase
        "PhonelinkLock" -> Icons.Filled.PhonelinkLock
        "PhonelinkOff" -> Icons.Filled.PhonelinkOff
        "PhonelinkRing" -> Icons.Filled.PhonelinkRing
        "PhonelinkSetup" -> Icons.Filled.PhonelinkSetup
        "Photo" -> Icons.Filled.Photo
        "PhotoAlbum" -> Icons.Filled.PhotoAlbum
        "PhotoCamera" -> Icons.Filled.PhotoCamera
        "PhotoCameraBack" -> Icons.Filled.PhotoCameraBack
        "PhotoCameraFront" -> Icons.Filled.PhotoCameraFront
        "PhotoFilter" -> Icons.Filled.PhotoFilter
        "PhotoLibrary" -> Icons.Filled.PhotoLibrary
        "PhotoSizeSelectActual" -> Icons.Filled.PhotoSizeSelectActual
        "PhotoSizeSelectLarge" -> Icons.Filled.PhotoSizeSelectLarge
        "PhotoSizeSelectSmall" -> Icons.Filled.PhotoSizeSelectSmall
        "Php" -> Icons.Filled.Php
        "Piano" -> Icons.Filled.Piano
        "PianoOff" -> Icons.Filled.PianoOff
        "PictureAsPdf" -> Icons.Filled.PictureAsPdf
        "PictureInPicture" -> Icons.Filled.PictureInPicture
        "PictureInPictureAlt" -> Icons.Filled.PictureInPictureAlt
        "PieChart" -> Icons.Filled.PieChart
        "PieChartOutline" -> Icons.Filled.PieChartOutline
        "Pin" -> Icons.Filled.Pin
        "PinDrop" -> Icons.Filled.PinDrop
        "PinEnd" -> Icons.Filled.PinEnd
        "PinInvoke" -> Icons.Filled.PinInvoke
        "Pinch" -> Icons.Filled.Pinch
        "PivotTableChart" -> Icons.Filled.PivotTableChart
        "Pix" -> Icons.Filled.Pix
        "Place" -> Icons.Filled.Place
        "Plagiarism" -> Icons.Filled.Plagiarism
        "PlayArrow" -> Icons.Filled.PlayArrow
        "PlayCircle" -> Icons.Filled.PlayCircle
        "PlayCircleFilled" -> Icons.Filled.PlayCircleFilled
        "PlayCircleOutline" -> Icons.Filled.PlayCircleOutline
        "PlayDisabled" -> Icons.Filled.PlayDisabled
        "PlayForWork" -> Icons.Filled.PlayForWork
        "PlayLesson" -> Icons.Filled.PlayLesson
        "PlaylistAdd" -> Icons.Filled.PlaylistAdd
        "PlaylistAddCheck" -> Icons.Filled.PlaylistAddCheck
        "PlaylistAddCheckCircle" -> Icons.Filled.PlaylistAddCheckCircle
        "PlaylistAddCircle" -> Icons.Filled.PlaylistAddCircle
        "PlaylistPlay" -> Icons.Filled.PlaylistPlay
        "PlaylistRemove" -> Icons.Filled.PlaylistRemove
        "Plumbing" -> Icons.Filled.Plumbing
        "PlusOne" -> Icons.Filled.PlusOne
        "Podcasts" -> Icons.Filled.Podcasts
        "PointOfSale" -> Icons.Filled.PointOfSale
        "Policy" -> Icons.Filled.Policy
        "Poll" -> Icons.Filled.Poll
        "Polyline" -> Icons.Filled.Polyline
        "Polymer" -> Icons.Filled.Polymer
        "Pool" -> Icons.Filled.Pool
        "PortableWifiOff" -> Icons.Filled.PortableWifiOff
        "Portrait" -> Icons.Filled.Portrait
        "PostAdd" -> Icons.Filled.PostAdd
        "Power" -> Icons.Filled.Power
        "PowerInput" -> Icons.Filled.PowerInput
        "PowerOff" -> Icons.Filled.PowerOff
        "PowerSettingsNew" -> Icons.Filled.PowerSettingsNew
        "PrecisionManufacturing" -> Icons.Filled.PrecisionManufacturing
        "PregnantWoman" -> Icons.Filled.PregnantWoman
        "PresentToAll" -> Icons.Filled.PresentToAll
        "Preview" -> Icons.Filled.Preview
        "PriceChange" -> Icons.Filled.PriceChange
        "PriceCheck" -> Icons.Filled.PriceCheck
        "Print" -> Icons.Filled.Print
        "PrintDisabled" -> Icons.Filled.PrintDisabled
        "PriorityHigh" -> Icons.Filled.PriorityHigh
        "PrivacyTip" -> Icons.Filled.PrivacyTip
        "PrivateConnectivity" -> Icons.Filled.PrivateConnectivity
        "ProductionQuantityLimits" -> Icons.Filled.ProductionQuantityLimits
        "Propane" -> Icons.Filled.Propane
        "PropaneTank" -> Icons.Filled.PropaneTank
        "Psychology" -> Icons.Filled.Psychology
        "PsychologyAlt" -> Icons.Filled.PsychologyAlt
        "Public" -> Icons.Filled.Public
        "PublicOff" -> Icons.Filled.PublicOff
        "Publish" -> Icons.Filled.Publish
        "PublishedWithChanges" -> Icons.Filled.PublishedWithChanges
        "PunchClock" -> Icons.Filled.PunchClock
        "PushPin" -> Icons.Filled.PushPin
        else -> Icons.Filled.Category
    }

    private fun iconQ(key: String): ImageVector = when (key) {
        "QrCode" -> Icons.Filled.QrCode
        "QrCode2" -> Icons.Filled.QrCode2
        "QrCodeScanner" -> Icons.Filled.QrCodeScanner
        "QueryBuilder" -> Icons.Filled.QueryBuilder
        "QueryStats" -> Icons.Filled.QueryStats
        "QuestionAnswer" -> Icons.Filled.QuestionAnswer
        "QuestionMark" -> Icons.Filled.QuestionMark
        "Queue" -> Icons.Filled.Queue
        "QueueMusic" -> Icons.Filled.QueueMusic
        "QueuePlayNext" -> Icons.Filled.QueuePlayNext
        "Quickreply" -> Icons.Filled.Quickreply
        "Quiz" -> Icons.Filled.Quiz
        else -> Icons.Filled.Category
    }

    private fun iconR(key: String): ImageVector = when (key) {
        "RMobiledata" -> Icons.Filled.RMobiledata
        "Radar" -> Icons.Filled.Radar
        "Radio" -> Icons.Filled.Radio
        "RadioButtonChecked" -> Icons.Filled.RadioButtonChecked
        "RadioButtonUnchecked" -> Icons.Filled.RadioButtonUnchecked
        "RailwayAlert" -> Icons.Filled.RailwayAlert
        "RamenDining" -> Icons.Filled.RamenDining
        "RampLeft" -> Icons.Filled.RampLeft
        "RampRight" -> Icons.Filled.RampRight
        "RateReview" -> Icons.Filled.RateReview
        "RawOff" -> Icons.Filled.RawOff
        "RawOn" -> Icons.Filled.RawOn
        "ReadMore" -> Icons.Filled.ReadMore
        "RealEstateAgent" -> Icons.Filled.RealEstateAgent
        "Receipt" -> Icons.Filled.Receipt
        "ReceiptLong" -> Icons.Filled.ReceiptLong
        "RecentActors" -> Icons.Filled.RecentActors
        "Recommend" -> Icons.Filled.Recommend
        "RecordVoiceOver" -> Icons.Filled.RecordVoiceOver
        "Rectangle" -> Icons.Filled.Rectangle
        "Recycling" -> Icons.Filled.Recycling
        "Redeem" -> Icons.Filled.Redeem
        "Redo" -> Icons.Filled.Redo
        "ReduceCapacity" -> Icons.Filled.ReduceCapacity
        "Refresh" -> Icons.Filled.Refresh
        "RememberMe" -> Icons.Filled.RememberMe
        "Remove" -> Icons.Filled.Remove
        "RemoveCircle" -> Icons.Filled.RemoveCircle
        "RemoveCircleOutline" -> Icons.Filled.RemoveCircleOutline
        "RemoveDone" -> Icons.Filled.RemoveDone
        "RemoveFromQueue" -> Icons.Filled.RemoveFromQueue
        "RemoveModerator" -> Icons.Filled.RemoveModerator
        "RemoveRedEye" -> Icons.Filled.RemoveRedEye
        "RemoveRoad" -> Icons.Filled.RemoveRoad
        "RemoveShoppingCart" -> Icons.Filled.RemoveShoppingCart
        "Reorder" -> Icons.Filled.Reorder
        "Repartition" -> Icons.Filled.Repartition
        "Repeat" -> Icons.Filled.Repeat
        "RepeatOn" -> Icons.Filled.RepeatOn
        "RepeatOne" -> Icons.Filled.RepeatOne
        "RepeatOneOn" -> Icons.Filled.RepeatOneOn
        "Replay" -> Icons.Filled.Replay
        "Replay10" -> Icons.Filled.Replay10
        "Replay30" -> Icons.Filled.Replay30
        "Replay5" -> Icons.Filled.Replay5
        "ReplayCircleFilled" -> Icons.Filled.ReplayCircleFilled
        "Reply" -> Icons.Filled.Reply
        "ReplyAll" -> Icons.Filled.ReplyAll
        "Report" -> Icons.Filled.Report
        "ReportGmailerrorred" -> Icons.Filled.ReportGmailerrorred
        "ReportOff" -> Icons.Filled.ReportOff
        "ReportProblem" -> Icons.Filled.ReportProblem
        "RequestPage" -> Icons.Filled.RequestPage
        "RequestQuote" -> Icons.Filled.RequestQuote
        "ResetTv" -> Icons.Filled.ResetTv
        "RestartAlt" -> Icons.Filled.RestartAlt
        "Restaurant" -> Icons.Filled.Restaurant
        "RestaurantMenu" -> Icons.Filled.RestaurantMenu
        "Restore" -> Icons.Filled.Restore
        "RestoreFromTrash" -> Icons.Filled.RestoreFromTrash
        "RestorePage" -> Icons.Filled.RestorePage
        "Reviews" -> Icons.Filled.Reviews
        "RiceBowl" -> Icons.Filled.RiceBowl
        "RingVolume" -> Icons.Filled.RingVolume
        "Rocket" -> Icons.Filled.Rocket
        "RocketLaunch" -> Icons.Filled.RocketLaunch
        "RollerShades" -> Icons.Filled.RollerShades
        "RollerShadesClosed" -> Icons.Filled.RollerShadesClosed
        "RollerSkating" -> Icons.Filled.RollerSkating
        "Roofing" -> Icons.Filled.Roofing
        "Room" -> Icons.Filled.Room
        "RoomPreferences" -> Icons.Filled.RoomPreferences
        "RoomService" -> Icons.Filled.RoomService
        "Rotate90DegreesCcw" -> Icons.Filled.Rotate90DegreesCcw
        "Rotate90DegreesCw" -> Icons.Filled.Rotate90DegreesCw
        "RotateLeft" -> Icons.Filled.RotateLeft
        "RotateRight" -> Icons.Filled.RotateRight
        "RoundaboutLeft" -> Icons.Filled.RoundaboutLeft
        "RoundaboutRight" -> Icons.Filled.RoundaboutRight
        "RoundedCorner" -> Icons.Filled.RoundedCorner
        "Route" -> Icons.Filled.Route
        "Router" -> Icons.Filled.Router
        "Rowing" -> Icons.Filled.Rowing
        "RssFeed" -> Icons.Filled.RssFeed
        "Rsvp" -> Icons.Filled.Rsvp
        "Rtt" -> Icons.Filled.Rtt
        "Rule" -> Icons.Filled.Rule
        "RuleFolder" -> Icons.Filled.RuleFolder
        "RunCircle" -> Icons.Filled.RunCircle
        "RunningWithErrors" -> Icons.Filled.RunningWithErrors
        "RvHookup" -> Icons.Filled.RvHookup
        else -> Icons.Filled.Category
    }

    private fun iconS(key: String): ImageVector = when (key) {
        "SafetyCheck" -> Icons.Filled.SafetyCheck
        "SafetyDivider" -> Icons.Filled.SafetyDivider
        "Sailing" -> Icons.Filled.Sailing
        "Sanitizer" -> Icons.Filled.Sanitizer
        "Satellite" -> Icons.Filled.Satellite
        "SatelliteAlt" -> Icons.Filled.SatelliteAlt
        "Save" -> Icons.Filled.Save
        "SaveAlt" -> Icons.Filled.SaveAlt
        "SaveAs" -> Icons.Filled.SaveAs
        "SavedSearch" -> Icons.Filled.SavedSearch
        "Savings" -> Icons.Filled.Savings
        "Scale" -> Icons.Filled.Scale
        "Scanner" -> Icons.Filled.Scanner
        "ScatterPlot" -> Icons.Filled.ScatterPlot
        "Schedule" -> Icons.Filled.Schedule
        "ScheduleSend" -> Icons.Filled.ScheduleSend
        "Schema" -> Icons.Filled.Schema
        "School" -> Icons.Filled.School
        "Science" -> Icons.Filled.Science
        "Score" -> Icons.Filled.Score
        "Scoreboard" -> Icons.Filled.Scoreboard
        "ScreenLockLandscape" -> Icons.Filled.ScreenLockLandscape
        "ScreenLockPortrait" -> Icons.Filled.ScreenLockPortrait
        "ScreenLockRotation" -> Icons.Filled.ScreenLockRotation
        "ScreenRotation" -> Icons.Filled.ScreenRotation
        "ScreenRotationAlt" -> Icons.Filled.ScreenRotationAlt
        "ScreenSearchDesktop" -> Icons.Filled.ScreenSearchDesktop
        "ScreenShare" -> Icons.Filled.ScreenShare
        "Screenshot" -> Icons.Filled.Screenshot
        "ScreenshotMonitor" -> Icons.Filled.ScreenshotMonitor
        "ScubaDiving" -> Icons.Filled.ScubaDiving
        "Sd" -> Icons.Filled.Sd
        "SdCard" -> Icons.Filled.SdCard
        "SdCardAlert" -> Icons.Filled.SdCardAlert
        "SdStorage" -> Icons.Filled.SdStorage
        "Search" -> Icons.Filled.Search
        "SearchOff" -> Icons.Filled.SearchOff
        "Security" -> Icons.Filled.Security
        "SecurityUpdate" -> Icons.Filled.SecurityUpdate
        "SecurityUpdateGood" -> Icons.Filled.SecurityUpdateGood
        "SecurityUpdateWarning" -> Icons.Filled.SecurityUpdateWarning
        "Segment" -> Icons.Filled.Segment
        "SelectAll" -> Icons.Filled.SelectAll
        "SelfImprovement" -> Icons.Filled.SelfImprovement
        "Sell" -> Icons.Filled.Sell
        "Send" -> Icons.Filled.Send
        "SendAndArchive" -> Icons.Filled.SendAndArchive
        "SendTimeExtension" -> Icons.Filled.SendTimeExtension
        "SendToMobile" -> Icons.Filled.SendToMobile
        "SensorDoor" -> Icons.Filled.SensorDoor
        "SensorOccupied" -> Icons.Filled.SensorOccupied
        "SensorWindow" -> Icons.Filled.SensorWindow
        "Sensors" -> Icons.Filled.Sensors
        "SensorsOff" -> Icons.Filled.SensorsOff
        "SentimentDissatisfied" -> Icons.Filled.SentimentDissatisfied
        "SentimentNeutral" -> Icons.Filled.SentimentNeutral
        "SentimentSatisfied" -> Icons.Filled.SentimentSatisfied
        "SentimentSatisfiedAlt" -> Icons.Filled.SentimentSatisfiedAlt
        "SentimentVeryDissatisfied" -> Icons.Filled.SentimentVeryDissatisfied
        "SentimentVerySatisfied" -> Icons.Filled.SentimentVerySatisfied
        "SetMeal" -> Icons.Filled.SetMeal
        "Settings" -> Icons.Filled.Settings
        "SettingsAccessibility" -> Icons.Filled.SettingsAccessibility
        "SettingsApplications" -> Icons.Filled.SettingsApplications
        "SettingsBackupRestore" -> Icons.Filled.SettingsBackupRestore
        "SettingsBluetooth" -> Icons.Filled.SettingsBluetooth
        "SettingsBrightness" -> Icons.Filled.SettingsBrightness
        "SettingsCell" -> Icons.Filled.SettingsCell
        "SettingsEthernet" -> Icons.Filled.SettingsEthernet
        "SettingsInputAntenna" -> Icons.Filled.SettingsInputAntenna
        "SettingsInputComponent" -> Icons.Filled.SettingsInputComponent
        "SettingsInputComposite" -> Icons.Filled.SettingsInputComposite
        "SettingsInputHdmi" -> Icons.Filled.SettingsInputHdmi
        "SettingsInputSvideo" -> Icons.Filled.SettingsInputSvideo
        "SettingsOverscan" -> Icons.Filled.SettingsOverscan
        "SettingsPhone" -> Icons.Filled.SettingsPhone
        "SettingsPower" -> Icons.Filled.SettingsPower
        "SettingsRemote" -> Icons.Filled.SettingsRemote
        "SettingsSuggest" -> Icons.Filled.SettingsSuggest
        "SettingsSystemDaydream" -> Icons.Filled.SettingsSystemDaydream
        "SettingsVoice" -> Icons.Filled.SettingsVoice
        "SevereCold" -> Icons.Filled.SevereCold
        "ShapeLine" -> Icons.Filled.ShapeLine
        "Share" -> Icons.Filled.Share
        "ShareLocation" -> Icons.Filled.ShareLocation
        "Shield" -> Icons.Filled.Shield
        "ShieldMoon" -> Icons.Filled.ShieldMoon
        "Shop" -> Icons.Filled.Shop
        "Shop2" -> Icons.Filled.Shop2
        "ShopTwo" -> Icons.Filled.ShopTwo
        "ShoppingBag" -> Icons.Filled.ShoppingBag
        "ShoppingBasket" -> Icons.Filled.ShoppingBasket
        "ShoppingCart" -> Icons.Filled.ShoppingCart
        "ShoppingCartCheckout" -> Icons.Filled.ShoppingCartCheckout
        "ShortText" -> Icons.Filled.ShortText
        "Shortcut" -> Icons.Filled.Shortcut
        "ShowChart" -> Icons.Filled.ShowChart
        "Shower" -> Icons.Filled.Shower
        "Shuffle" -> Icons.Filled.Shuffle
        "ShuffleOn" -> Icons.Filled.ShuffleOn
        "ShutterSpeed" -> Icons.Filled.ShutterSpeed
        "Sick" -> Icons.Filled.Sick
        "SignLanguage" -> Icons.Filled.SignLanguage
        "SignalCellular0Bar" -> Icons.Filled.SignalCellular0Bar
        "SignalCellular4Bar" -> Icons.Filled.SignalCellular4Bar
        "SignalCellularAlt" -> Icons.Filled.SignalCellularAlt
        "SignalCellularAlt1Bar" -> Icons.Filled.SignalCellularAlt1Bar
        "SignalCellularAlt2Bar" -> Icons.Filled.SignalCellularAlt2Bar
        "SignalCellularConnectedNoInternet0Bar" -> Icons.Filled.SignalCellularConnectedNoInternet0Bar
        "SignalCellularConnectedNoInternet4Bar" -> Icons.Filled.SignalCellularConnectedNoInternet4Bar
        "SignalCellularNoSim" -> Icons.Filled.SignalCellularNoSim
        "SignalCellularNodata" -> Icons.Filled.SignalCellularNodata
        "SignalCellularNull" -> Icons.Filled.SignalCellularNull
        "SignalCellularOff" -> Icons.Filled.SignalCellularOff
        "SignalWifi0Bar" -> Icons.Filled.SignalWifi0Bar
        "SignalWifi4Bar" -> Icons.Filled.SignalWifi4Bar
        "SignalWifi4BarLock" -> Icons.Filled.SignalWifi4BarLock
        "SignalWifiBad" -> Icons.Filled.SignalWifiBad
        "SignalWifiConnectedNoInternet4" -> Icons.Filled.SignalWifiConnectedNoInternet4
        "SignalWifiOff" -> Icons.Filled.SignalWifiOff
        "SignalWifiStatusbar4Bar" -> Icons.Filled.SignalWifiStatusbar4Bar
        "SignalWifiStatusbarConnectedNoInternet4" -> Icons.Filled.SignalWifiStatusbarConnectedNoInternet4
        "SignalWifiStatusbarNull" -> Icons.Filled.SignalWifiStatusbarNull
        "Signpost" -> Icons.Filled.Signpost
        "SimCard" -> Icons.Filled.SimCard
        "SimCardAlert" -> Icons.Filled.SimCardAlert
        "SimCardDownload" -> Icons.Filled.SimCardDownload
        "SingleBed" -> Icons.Filled.SingleBed
        "Sip" -> Icons.Filled.Sip
        "Skateboarding" -> Icons.Filled.Skateboarding
        "SkipNext" -> Icons.Filled.SkipNext
        "SkipPrevious" -> Icons.Filled.SkipPrevious
        "Sledding" -> Icons.Filled.Sledding
        "Slideshow" -> Icons.Filled.Slideshow
        "SlowMotionVideo" -> Icons.Filled.SlowMotionVideo
        "SmartButton" -> Icons.Filled.SmartButton
        "SmartDisplay" -> Icons.Filled.SmartDisplay
        "SmartScreen" -> Icons.Filled.SmartScreen
        "SmartToy" -> Icons.Filled.SmartToy
        "Smartphone" -> Icons.Filled.Smartphone
        "SmokeFree" -> Icons.Filled.SmokeFree
        "SmokingRooms" -> Icons.Filled.SmokingRooms
        "Sms" -> Icons.Filled.Sms
        "SmsFailed" -> Icons.Filled.SmsFailed
        "SnippetFolder" -> Icons.Filled.SnippetFolder
        "Snooze" -> Icons.Filled.Snooze
        "Snowboarding" -> Icons.Filled.Snowboarding
        "Snowmobile" -> Icons.Filled.Snowmobile
        "Snowshoeing" -> Icons.Filled.Snowshoeing
        "Soap" -> Icons.Filled.Soap
        "SocialDistance" -> Icons.Filled.SocialDistance
        "SolarPower" -> Icons.Filled.SolarPower
        "Sort" -> Icons.Filled.Sort
        "SortByAlpha" -> Icons.Filled.SortByAlpha
        "Sos" -> Icons.Filled.Sos
        "SoupKitchen" -> Icons.Filled.SoupKitchen
        "Source" -> Icons.Filled.Source
        "South" -> Icons.Filled.South
        "SouthAmerica" -> Icons.Filled.SouthAmerica
        "SouthEast" -> Icons.Filled.SouthEast
        "SouthWest" -> Icons.Filled.SouthWest
        "Spa" -> Icons.Filled.Spa
        "SpaceBar" -> Icons.Filled.SpaceBar
        "SpaceDashboard" -> Icons.Filled.SpaceDashboard
        "SpatialAudio" -> Icons.Filled.SpatialAudio
        "SpatialAudioOff" -> Icons.Filled.SpatialAudioOff
        "SpatialTracking" -> Icons.Filled.SpatialTracking
        "Speaker" -> Icons.Filled.Speaker
        "SpeakerGroup" -> Icons.Filled.SpeakerGroup
        "SpeakerNotes" -> Icons.Filled.SpeakerNotes
        "SpeakerNotesOff" -> Icons.Filled.SpeakerNotesOff
        "SpeakerPhone" -> Icons.Filled.SpeakerPhone
        "Speed" -> Icons.Filled.Speed
        "Spellcheck" -> Icons.Filled.Spellcheck
        "Splitscreen" -> Icons.Filled.Splitscreen
        "Spoke" -> Icons.Filled.Spoke
        "Sports" -> Icons.Filled.Sports
        "SportsBar" -> Icons.Filled.SportsBar
        "SportsBaseball" -> Icons.Filled.SportsBaseball
        "SportsBasketball" -> Icons.Filled.SportsBasketball
        "SportsCricket" -> Icons.Filled.SportsCricket
        "SportsEsports" -> Icons.Filled.SportsEsports
        "SportsFootball" -> Icons.Filled.SportsFootball
        "SportsGolf" -> Icons.Filled.SportsGolf
        "SportsGymnastics" -> Icons.Filled.SportsGymnastics
        "SportsHandball" -> Icons.Filled.SportsHandball
        "SportsHockey" -> Icons.Filled.SportsHockey
        "SportsKabaddi" -> Icons.Filled.SportsKabaddi
        "SportsMartialArts" -> Icons.Filled.SportsMartialArts
        "SportsMma" -> Icons.Filled.SportsMma
        "SportsMotorsports" -> Icons.Filled.SportsMotorsports
        "SportsRugby" -> Icons.Filled.SportsRugby
        "SportsScore" -> Icons.Filled.SportsScore
        "SportsSoccer" -> Icons.Filled.SportsSoccer
        "SportsTennis" -> Icons.Filled.SportsTennis
        "SportsVolleyball" -> Icons.Filled.SportsVolleyball
        "Square" -> Icons.Filled.Square
        "SquareFoot" -> Icons.Filled.SquareFoot
        "SsidChart" -> Icons.Filled.SsidChart
        "StackedBarChart" -> Icons.Filled.StackedBarChart
        "StackedLineChart" -> Icons.Filled.StackedLineChart
        "Stadium" -> Icons.Filled.Stadium
        "Stairs" -> Icons.Filled.Stairs
        "Star" -> Icons.Filled.Star
        "StarBorder" -> Icons.Filled.StarBorder
        "StarBorderPurple500" -> Icons.Filled.StarBorderPurple500
        "StarHalf" -> Icons.Filled.StarHalf
        "StarOutline" -> Icons.Filled.StarOutline
        "StarPurple500" -> Icons.Filled.StarPurple500
        "StarRate" -> Icons.Filled.StarRate
        "Stars" -> Icons.Filled.Stars
        "Start" -> Icons.Filled.Start
        "StayCurrentLandscape" -> Icons.Filled.StayCurrentLandscape
        "StayCurrentPortrait" -> Icons.Filled.StayCurrentPortrait
        "StayPrimaryLandscape" -> Icons.Filled.StayPrimaryLandscape
        "StayPrimaryPortrait" -> Icons.Filled.StayPrimaryPortrait
        "StickyNote2" -> Icons.Filled.StickyNote2
        "Stop" -> Icons.Filled.Stop
        "StopCircle" -> Icons.Filled.StopCircle
        "StopScreenShare" -> Icons.Filled.StopScreenShare
        "Storage" -> Icons.Filled.Storage
        "Store" -> Icons.Filled.Store
        "StoreMallDirectory" -> Icons.Filled.StoreMallDirectory
        "Storefront" -> Icons.Filled.Storefront
        "Storm" -> Icons.Filled.Storm
        "Straight" -> Icons.Filled.Straight
        "Straighten" -> Icons.Filled.Straighten
        "Stream" -> Icons.Filled.Stream
        "Streetview" -> Icons.Filled.Streetview
        "StrikethroughS" -> Icons.Filled.StrikethroughS
        "Stroller" -> Icons.Filled.Stroller
        "Style" -> Icons.Filled.Style
        "SubdirectoryArrowLeft" -> Icons.Filled.SubdirectoryArrowLeft
        "SubdirectoryArrowRight" -> Icons.Filled.SubdirectoryArrowRight
        "Subject" -> Icons.Filled.Subject
        "Subscript" -> Icons.Filled.Subscript
        "Subscriptions" -> Icons.Filled.Subscriptions
        "Subtitles" -> Icons.Filled.Subtitles
        "SubtitlesOff" -> Icons.Filled.SubtitlesOff
        "Subway" -> Icons.Filled.Subway
        "Summarize" -> Icons.Filled.Summarize
        "Superscript" -> Icons.Filled.Superscript
        "SupervisedUserCircle" -> Icons.Filled.SupervisedUserCircle
        "SupervisorAccount" -> Icons.Filled.SupervisorAccount
        "Support" -> Icons.Filled.Support
        "SupportAgent" -> Icons.Filled.SupportAgent
        "Surfing" -> Icons.Filled.Surfing
        "SurroundSound" -> Icons.Filled.SurroundSound
        "SwapCalls" -> Icons.Filled.SwapCalls
        "SwapHoriz" -> Icons.Filled.SwapHoriz
        "SwapHorizontalCircle" -> Icons.Filled.SwapHorizontalCircle
        "SwapVert" -> Icons.Filled.SwapVert
        "SwapVerticalCircle" -> Icons.Filled.SwapVerticalCircle
        "Swipe" -> Icons.Filled.Swipe
        "SwipeDown" -> Icons.Filled.SwipeDown
        "SwipeDownAlt" -> Icons.Filled.SwipeDownAlt
        "SwipeLeft" -> Icons.Filled.SwipeLeft
        "SwipeLeftAlt" -> Icons.Filled.SwipeLeftAlt
        "SwipeRight" -> Icons.Filled.SwipeRight
        "SwipeRightAlt" -> Icons.Filled.SwipeRightAlt
        "SwipeUp" -> Icons.Filled.SwipeUp
        "SwipeUpAlt" -> Icons.Filled.SwipeUpAlt
        "SwipeVertical" -> Icons.Filled.SwipeVertical
        "SwitchAccessShortcut" -> Icons.Filled.SwitchAccessShortcut
        "SwitchAccessShortcutAdd" -> Icons.Filled.SwitchAccessShortcutAdd
        "SwitchAccount" -> Icons.Filled.SwitchAccount
        "SwitchCamera" -> Icons.Filled.SwitchCamera
        "SwitchLeft" -> Icons.Filled.SwitchLeft
        "SwitchRight" -> Icons.Filled.SwitchRight
        "SwitchVideo" -> Icons.Filled.SwitchVideo
        "Synagogue" -> Icons.Filled.Synagogue
        "Sync" -> Icons.Filled.Sync
        "SyncAlt" -> Icons.Filled.SyncAlt
        "SyncDisabled" -> Icons.Filled.SyncDisabled
        "SyncLock" -> Icons.Filled.SyncLock
        "SyncProblem" -> Icons.Filled.SyncProblem
        "SystemSecurityUpdate" -> Icons.Filled.SystemSecurityUpdate
        "SystemSecurityUpdateGood" -> Icons.Filled.SystemSecurityUpdateGood
        "SystemSecurityUpdateWarning" -> Icons.Filled.SystemSecurityUpdateWarning
        "SystemUpdate" -> Icons.Filled.SystemUpdate
        "SystemUpdateAlt" -> Icons.Filled.SystemUpdateAlt
        else -> Icons.Filled.Category
    }

    private fun iconT(key: String): ImageVector = when (key) {
        "Tab" -> Icons.Filled.Tab
        "TabUnselected" -> Icons.Filled.TabUnselected
        "TableBar" -> Icons.Filled.TableBar
        "TableChart" -> Icons.Filled.TableChart
        "TableRestaurant" -> Icons.Filled.TableRestaurant
        "TableRows" -> Icons.Filled.TableRows
        "TableView" -> Icons.Filled.TableView
        "Tablet" -> Icons.Filled.Tablet
        "TabletAndroid" -> Icons.Filled.TabletAndroid
        "TabletMac" -> Icons.Filled.TabletMac
        "Tag" -> Icons.Filled.Tag
        "TagFaces" -> Icons.Filled.TagFaces
        "TakeoutDining" -> Icons.Filled.TakeoutDining
        "TapAndPlay" -> Icons.Filled.TapAndPlay
        "Tapas" -> Icons.Filled.Tapas
        "Task" -> Icons.Filled.Task
        "TaskAlt" -> Icons.Filled.TaskAlt
        "TaxiAlert" -> Icons.Filled.TaxiAlert
        "TempleBuddhist" -> Icons.Filled.TempleBuddhist
        "TempleHindu" -> Icons.Filled.TempleHindu
        "Terminal" -> Icons.Filled.Terminal
        "Terrain" -> Icons.Filled.Terrain
        "TextDecrease" -> Icons.Filled.TextDecrease
        "TextFields" -> Icons.Filled.TextFields
        "TextFormat" -> Icons.Filled.TextFormat
        "TextIncrease" -> Icons.Filled.TextIncrease
        "TextRotateUp" -> Icons.Filled.TextRotateUp
        "TextRotateVertical" -> Icons.Filled.TextRotateVertical
        "TextRotationAngledown" -> Icons.Filled.TextRotationAngledown
        "TextRotationAngleup" -> Icons.Filled.TextRotationAngleup
        "TextRotationDown" -> Icons.Filled.TextRotationDown
        "TextRotationNone" -> Icons.Filled.TextRotationNone
        "TextSnippet" -> Icons.Filled.TextSnippet
        "Textsms" -> Icons.Filled.Textsms
        "Texture" -> Icons.Filled.Texture
        "TheaterComedy" -> Icons.Filled.TheaterComedy
        "Theaters" -> Icons.Filled.Theaters
        "Thermostat" -> Icons.Filled.Thermostat
        "ThermostatAuto" -> Icons.Filled.ThermostatAuto
        "ThumbDown" -> Icons.Filled.ThumbDown
        "ThumbDownAlt" -> Icons.Filled.ThumbDownAlt
        "ThumbDownOffAlt" -> Icons.Filled.ThumbDownOffAlt
        "ThumbUp" -> Icons.Filled.ThumbUp
        "ThumbUpAlt" -> Icons.Filled.ThumbUpAlt
        "ThumbUpOffAlt" -> Icons.Filled.ThumbUpOffAlt
        "ThumbsUpDown" -> Icons.Filled.ThumbsUpDown
        "Thunderstorm" -> Icons.Filled.Thunderstorm
        "TimeToLeave" -> Icons.Filled.TimeToLeave
        "Timelapse" -> Icons.Filled.Timelapse
        "Timeline" -> Icons.Filled.Timeline
        "Timer" -> Icons.Filled.Timer
        "Timer10" -> Icons.Filled.Timer10
        "Timer10Select" -> Icons.Filled.Timer10Select
        "Timer3" -> Icons.Filled.Timer3
        "Timer3Select" -> Icons.Filled.Timer3Select
        "TimerOff" -> Icons.Filled.TimerOff
        "TipsAndUpdates" -> Icons.Filled.TipsAndUpdates
        "TireRepair" -> Icons.Filled.TireRepair
        "Title" -> Icons.Filled.Title
        "Toc" -> Icons.Filled.Toc
        "Today" -> Icons.Filled.Today
        "ToggleOff" -> Icons.Filled.ToggleOff
        "ToggleOn" -> Icons.Filled.ToggleOn
        "Token" -> Icons.Filled.Token
        "Toll" -> Icons.Filled.Toll
        "Tonality" -> Icons.Filled.Tonality
        "Topic" -> Icons.Filled.Topic
        "Tornado" -> Icons.Filled.Tornado
        "TouchApp" -> Icons.Filled.TouchApp
        "Tour" -> Icons.Filled.Tour
        "Toys" -> Icons.Filled.Toys
        "TrackChanges" -> Icons.Filled.TrackChanges
        "Traffic" -> Icons.Filled.Traffic
        "Train" -> Icons.Filled.Train
        "Tram" -> Icons.Filled.Tram
        "Transcribe" -> Icons.Filled.Transcribe
        "TransferWithinAStation" -> Icons.Filled.TransferWithinAStation
        "Transform" -> Icons.Filled.Transform
        "Transgender" -> Icons.Filled.Transgender
        "TransitEnterexit" -> Icons.Filled.TransitEnterexit
        "Translate" -> Icons.Filled.Translate
        "TravelExplore" -> Icons.Filled.TravelExplore
        "TrendingDown" -> Icons.Filled.TrendingDown
        "TrendingFlat" -> Icons.Filled.TrendingFlat
        "TrendingUp" -> Icons.Filled.TrendingUp
        "TripOrigin" -> Icons.Filled.TripOrigin
        "Troubleshoot" -> Icons.Filled.Troubleshoot
        "Try" -> Icons.Filled.Try
        "Tsunami" -> Icons.Filled.Tsunami
        "Tty" -> Icons.Filled.Tty
        "Tune" -> Icons.Filled.Tune
        "Tungsten" -> Icons.Filled.Tungsten
        "TurnLeft" -> Icons.Filled.TurnLeft
        "TurnRight" -> Icons.Filled.TurnRight
        "TurnSharpLeft" -> Icons.Filled.TurnSharpLeft
        "TurnSharpRight" -> Icons.Filled.TurnSharpRight
        "TurnSlightLeft" -> Icons.Filled.TurnSlightLeft
        "TurnSlightRight" -> Icons.Filled.TurnSlightRight
        "TurnedIn" -> Icons.Filled.TurnedIn
        "TurnedInNot" -> Icons.Filled.TurnedInNot
        "Tv" -> Icons.Filled.Tv
        "TvOff" -> Icons.Filled.TvOff
        "TwoWheeler" -> Icons.Filled.TwoWheeler
        "TypeSpecimen" -> Icons.Filled.TypeSpecimen
        else -> Icons.Filled.Category
    }

    private fun iconU(key: String): ImageVector = when (key) {
        "UTurnLeft" -> Icons.Filled.UTurnLeft
        "UTurnRight" -> Icons.Filled.UTurnRight
        "Umbrella" -> Icons.Filled.Umbrella
        "Unarchive" -> Icons.Filled.Unarchive
        "Undo" -> Icons.Filled.Undo
        "UnfoldLess" -> Icons.Filled.UnfoldLess
        "UnfoldLessDouble" -> Icons.Filled.UnfoldLessDouble
        "UnfoldMore" -> Icons.Filled.UnfoldMore
        "UnfoldMoreDouble" -> Icons.Filled.UnfoldMoreDouble
        "Unpublished" -> Icons.Filled.Unpublished
        "Unsubscribe" -> Icons.Filled.Unsubscribe
        "Upcoming" -> Icons.Filled.Upcoming
        "Update" -> Icons.Filled.Update
        "UpdateDisabled" -> Icons.Filled.UpdateDisabled
        "Upgrade" -> Icons.Filled.Upgrade
        "Upload" -> Icons.Filled.Upload
        "UploadFile" -> Icons.Filled.UploadFile
        "Usb" -> Icons.Filled.Usb
        "UsbOff" -> Icons.Filled.UsbOff
        else -> Icons.Filled.Category
    }

    private fun iconV(key: String): ImageVector = when (key) {
        "Vaccines" -> Icons.Filled.Vaccines
        "VapeFree" -> Icons.Filled.VapeFree
        "VapingRooms" -> Icons.Filled.VapingRooms
        "Verified" -> Icons.Filled.Verified
        "VerifiedUser" -> Icons.Filled.VerifiedUser
        "VerticalAlignBottom" -> Icons.Filled.VerticalAlignBottom
        "VerticalAlignCenter" -> Icons.Filled.VerticalAlignCenter
        "VerticalAlignTop" -> Icons.Filled.VerticalAlignTop
        "VerticalDistribute" -> Icons.Filled.VerticalDistribute
        "VerticalShades" -> Icons.Filled.VerticalShades
        "VerticalShadesClosed" -> Icons.Filled.VerticalShadesClosed
        "VerticalSplit" -> Icons.Filled.VerticalSplit
        "Vibration" -> Icons.Filled.Vibration
        "VideoCall" -> Icons.Filled.VideoCall
        "VideoCameraBack" -> Icons.Filled.VideoCameraBack
        "VideoCameraFront" -> Icons.Filled.VideoCameraFront
        "VideoChat" -> Icons.Filled.VideoChat
        "VideoFile" -> Icons.Filled.VideoFile
        "VideoLabel" -> Icons.Filled.VideoLabel
        "VideoLibrary" -> Icons.Filled.VideoLibrary
        "VideoSettings" -> Icons.Filled.VideoSettings
        "VideoStable" -> Icons.Filled.VideoStable
        "Videocam" -> Icons.Filled.Videocam
        "VideocamOff" -> Icons.Filled.VideocamOff
        "VideogameAsset" -> Icons.Filled.VideogameAsset
        "VideogameAssetOff" -> Icons.Filled.VideogameAssetOff
        "ViewAgenda" -> Icons.Filled.ViewAgenda
        "ViewArray" -> Icons.Filled.ViewArray
        "ViewCarousel" -> Icons.Filled.ViewCarousel
        "ViewColumn" -> Icons.Filled.ViewColumn
        "ViewComfy" -> Icons.Filled.ViewComfy
        "ViewComfyAlt" -> Icons.Filled.ViewComfyAlt
        "ViewCompact" -> Icons.Filled.ViewCompact
        "ViewCompactAlt" -> Icons.Filled.ViewCompactAlt
        "ViewCozy" -> Icons.Filled.ViewCozy
        "ViewDay" -> Icons.Filled.ViewDay
        "ViewHeadline" -> Icons.Filled.ViewHeadline
        "ViewInAr" -> Icons.Filled.ViewInAr
        "ViewKanban" -> Icons.Filled.ViewKanban
        "ViewList" -> Icons.Filled.ViewList
        "ViewModule" -> Icons.Filled.ViewModule
        "ViewQuilt" -> Icons.Filled.ViewQuilt
        "ViewSidebar" -> Icons.Filled.ViewSidebar
        "ViewStream" -> Icons.Filled.ViewStream
        "ViewTimeline" -> Icons.Filled.ViewTimeline
        "ViewWeek" -> Icons.Filled.ViewWeek
        "Vignette" -> Icons.Filled.Vignette
        "Villa" -> Icons.Filled.Villa
        "Visibility" -> Icons.Filled.Visibility
        "VisibilityOff" -> Icons.Filled.VisibilityOff
        "VoiceChat" -> Icons.Filled.VoiceChat
        "VoiceOverOff" -> Icons.Filled.VoiceOverOff
        "Voicemail" -> Icons.Filled.Voicemail
        "Volcano" -> Icons.Filled.Volcano
        "VolumeDown" -> Icons.Filled.VolumeDown
        "VolumeMute" -> Icons.Filled.VolumeMute
        "VolumeOff" -> Icons.Filled.VolumeOff
        "VolumeUp" -> Icons.Filled.VolumeUp
        "VolunteerActivism" -> Icons.Filled.VolunteerActivism
        "VpnKey" -> Icons.Filled.VpnKey
        "VpnKeyOff" -> Icons.Filled.VpnKeyOff
        "VpnLock" -> Icons.Filled.VpnLock
        "Vrpano" -> Icons.Filled.Vrpano
        else -> Icons.Filled.Category
    }

    private fun iconW(key: String): ImageVector = when (key) {
        "Wallet" -> Icons.Filled.Wallet
        "Wallpaper" -> Icons.Filled.Wallpaper
        "Warehouse" -> Icons.Filled.Warehouse
        "Warning" -> Icons.Filled.Warning
        "WarningAmber" -> Icons.Filled.WarningAmber
        "Wash" -> Icons.Filled.Wash
        "Watch" -> Icons.Filled.Watch
        "WatchLater" -> Icons.Filled.WatchLater
        "WatchOff" -> Icons.Filled.WatchOff
        "Water" -> Icons.Filled.Water
        "WaterDamage" -> Icons.Filled.WaterDamage
        "WaterDrop" -> Icons.Filled.WaterDrop
        "WaterfallChart" -> Icons.Filled.WaterfallChart
        "Waves" -> Icons.Filled.Waves
        "WavingHand" -> Icons.Filled.WavingHand
        "WbAuto" -> Icons.Filled.WbAuto
        "WbCloudy" -> Icons.Filled.WbCloudy
        "WbIncandescent" -> Icons.Filled.WbIncandescent
        "WbIridescent" -> Icons.Filled.WbIridescent
        "WbShade" -> Icons.Filled.WbShade
        "WbSunny" -> Icons.Filled.WbSunny
        "WbTwilight" -> Icons.Filled.WbTwilight
        "Wc" -> Icons.Filled.Wc
        "Web" -> Icons.Filled.Web
        "WebAsset" -> Icons.Filled.WebAsset
        "WebAssetOff" -> Icons.Filled.WebAssetOff
        "WebStories" -> Icons.Filled.WebStories
        "Webhook" -> Icons.Filled.Webhook
        "Weekend" -> Icons.Filled.Weekend
        "West" -> Icons.Filled.West
        "Whatsapp" -> Icons.Filled.Whatsapp
        "Whatshot" -> Icons.Filled.Whatshot
        "WheelchairPickup" -> Icons.Filled.WheelchairPickup
        "WhereToVote" -> Icons.Filled.WhereToVote
        "Widgets" -> Icons.Filled.Widgets
        "WidthFull" -> Icons.Filled.WidthFull
        "WidthNormal" -> Icons.Filled.WidthNormal
        "WidthWide" -> Icons.Filled.WidthWide
        "Wifi" -> Icons.Filled.Wifi
        "Wifi1Bar" -> Icons.Filled.Wifi1Bar
        "Wifi2Bar" -> Icons.Filled.Wifi2Bar
        "WifiCalling" -> Icons.Filled.WifiCalling
        "WifiCalling3" -> Icons.Filled.WifiCalling3
        "WifiChannel" -> Icons.Filled.WifiChannel
        "WifiFind" -> Icons.Filled.WifiFind
        "WifiLock" -> Icons.Filled.WifiLock
        "WifiOff" -> Icons.Filled.WifiOff
        "WifiPassword" -> Icons.Filled.WifiPassword
        "WifiProtectedSetup" -> Icons.Filled.WifiProtectedSetup
        "WifiTethering" -> Icons.Filled.WifiTethering
        "WifiTetheringError" -> Icons.Filled.WifiTetheringError
        "WifiTetheringErrorRounded" -> Icons.Filled.WifiTetheringErrorRounded
        "WifiTetheringOff" -> Icons.Filled.WifiTetheringOff
        "WindPower" -> Icons.Filled.WindPower
        "Window" -> Icons.Filled.Window
        "WineBar" -> Icons.Filled.WineBar
        "Woman" -> Icons.Filled.Woman
        "Woman2" -> Icons.Filled.Woman2
        "Work" -> Icons.Filled.Work
        "WorkHistory" -> Icons.Filled.WorkHistory
        "WorkOff" -> Icons.Filled.WorkOff
        "WorkOutline" -> Icons.Filled.WorkOutline
        "WorkspacePremium" -> Icons.Filled.WorkspacePremium
        "Workspaces" -> Icons.Filled.Workspaces
        "WrapText" -> Icons.Filled.WrapText
        "WrongLocation" -> Icons.Filled.WrongLocation
        "Wysiwyg" -> Icons.Filled.Wysiwyg
        else -> Icons.Filled.Category
    }

    private fun iconY(key: String): ImageVector = when (key) {
        "Yard" -> Icons.Filled.Yard
        "YoutubeSearchedFor" -> Icons.Filled.YoutubeSearchedFor
        else -> Icons.Filled.Category
    }

    private fun iconZ(key: String): ImageVector = when (key) {
        "ZoomIn" -> Icons.Filled.ZoomIn
        "ZoomInMap" -> Icons.Filled.ZoomInMap
        "ZoomOut" -> Icons.Filled.ZoomOut
        "ZoomOutMap" -> Icons.Filled.ZoomOutMap
        else -> Icons.Filled.Category
    }

    private fun iconUnderscore(key: String): ImageVector = when (key) {
        "_10k" -> Icons.Filled._10k
        "_10mp" -> Icons.Filled._10mp
        "_11mp" -> Icons.Filled._11mp
        "_123" -> Icons.Filled._123
        "_12mp" -> Icons.Filled._12mp
        "_13mp" -> Icons.Filled._13mp
        "_14mp" -> Icons.Filled._14mp
        "_15mp" -> Icons.Filled._15mp
        "_16mp" -> Icons.Filled._16mp
        "_17mp" -> Icons.Filled._17mp
        "_18UpRating" -> Icons.Filled._18UpRating
        "_18mp" -> Icons.Filled._18mp
        "_19mp" -> Icons.Filled._19mp
        "_1k" -> Icons.Filled._1k
        "_1kPlus" -> Icons.Filled._1kPlus
        "_1xMobiledata" -> Icons.Filled._1xMobiledata
        "_20mp" -> Icons.Filled._20mp
        "_21mp" -> Icons.Filled._21mp
        "_22mp" -> Icons.Filled._22mp
        "_23mp" -> Icons.Filled._23mp
        "_24mp" -> Icons.Filled._24mp
        "_2k" -> Icons.Filled._2k
        "_2kPlus" -> Icons.Filled._2kPlus
        "_2mp" -> Icons.Filled._2mp
        "_30fps" -> Icons.Filled._30fps
        "_30fpsSelect" -> Icons.Filled._30fpsSelect
        "_360" -> Icons.Filled._360
        "_3dRotation" -> Icons.Filled._3dRotation
        "_3gMobiledata" -> Icons.Filled._3gMobiledata
        "_3k" -> Icons.Filled._3k
        "_3kPlus" -> Icons.Filled._3kPlus
        "_3mp" -> Icons.Filled._3mp
        "_3p" -> Icons.Filled._3p
        "_4gMobiledata" -> Icons.Filled._4gMobiledata
        "_4gPlusMobiledata" -> Icons.Filled._4gPlusMobiledata
        "_4k" -> Icons.Filled._4k
        "_4kPlus" -> Icons.Filled._4kPlus
        "_4mp" -> Icons.Filled._4mp
        "_5g" -> Icons.Filled._5g
        "_5k" -> Icons.Filled._5k
        "_5kPlus" -> Icons.Filled._5kPlus
        "_5mp" -> Icons.Filled._5mp
        "_60fps" -> Icons.Filled._60fps
        "_60fpsSelect" -> Icons.Filled._60fpsSelect
        "_6FtApart" -> Icons.Filled._6FtApart
        "_6k" -> Icons.Filled._6k
        "_6kPlus" -> Icons.Filled._6kPlus
        "_6mp" -> Icons.Filled._6mp
        "_7k" -> Icons.Filled._7k
        "_7kPlus" -> Icons.Filled._7kPlus
        "_7mp" -> Icons.Filled._7mp
        "_8k" -> Icons.Filled._8k
        "_8kPlus" -> Icons.Filled._8kPlus
        "_8mp" -> Icons.Filled._8mp
        "_9k" -> Icons.Filled._9k
        "_9kPlus" -> Icons.Filled._9kPlus
        "_9mp" -> Icons.Filled._9mp
        else -> Icons.Filled.Category
    }
}
