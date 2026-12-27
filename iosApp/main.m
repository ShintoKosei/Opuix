#import <Foundation/Foundation.h>
#import <Metal/Metal.h>
#import <OpuixGallery/OpuixGallery.h>
#import <QuartzCore/QuartzCore.h>
#import <UIKit/UIKit.h>
#import <stdio.h>
#import <stdlib.h>

@interface OpuixHeadlessViewController : UIViewController
- (instancetype)initWithStatus:(NSString *)status;
@end

@implementation OpuixHeadlessViewController {
    NSString *_verificationStatus;
    NSInteger _tapCount;
    UIButton *_tapButton;
}

- (instancetype)initWithStatus:(NSString *)status {
    self = [super initWithNibName:nil bundle:nil];
    if (self) {
        _verificationStatus = [status copy];
        _tapCount = 0;
    }
    return self;
}

- (void)viewDidLoad {
    [super viewDidLoad];

    UIColor *paperBg = [UIColor colorWithRed:0.980 green:0.973 blue:0.961 alpha:1.0];
    UIColor *accent = [UIColor colorWithRed:0.561 green:0.290 blue:0.298 alpha:1.0];
    UIColor *accentSoft = [UIColor colorWithRed:0.561 green:0.290 blue:0.298 alpha:0.12];
    UIColor *inkPrimary = [UIColor colorWithRed:0.125 green:0.118 blue:0.110 alpha:1.0];
    UIColor *inkSecondary = [UIColor colorWithRed:0.360 green:0.340 blue:0.320 alpha:1.0];
    UIColor *inkBody = [UIColor colorWithRed:0.220 green:0.200 blue:0.180 alpha:1.0];
    UIColor *hairline = [UIColor colorWithRed:0.880 green:0.860 blue:0.830 alpha:1.0];

    self.view.backgroundColor = paperBg;

    // Centered interactive tap target covering logical (195, 422) on 390x844.
    _tapButton = [UIButton buttonWithType:UIButtonTypeSystem];
    _tapButton.translatesAutoresizingMaskIntoConstraints = NO;
    _tapButton.backgroundColor = accent;
    _tapButton.layer.cornerRadius = 28.0;
    _tapButton.clipsToBounds = YES;
    _tapButton.titleLabel.font = [UIFont boldSystemFontOfSize:17.0];
    [_tapButton setTitleColor:[UIColor whiteColor] forState:UIControlStateNormal];
    [_tapButton setTitle:@"Verify Tap (0)" forState:UIControlStateNormal];
    [_tapButton addTarget:self action:@selector(handleVerifyTap:) forControlEvents:UIControlEventTouchUpInside];
    [self.view addSubview:_tapButton];

    // Header stack anchored above the centered button.
    UIView *badgeView = [[UIView alloc] init];
    badgeView.translatesAutoresizingMaskIntoConstraints = NO;
    badgeView.backgroundColor = accentSoft;
    badgeView.layer.cornerRadius = 13.0;
    badgeView.clipsToBounds = YES;
    [self.view addSubview:badgeView];

    UILabel *badgeLabel = [[UILabel alloc] init];
    badgeLabel.translatesAutoresizingMaskIntoConstraints = NO;
    badgeLabel.text = @"OPUIX";
    badgeLabel.textColor = accent;
    badgeLabel.font = [UIFont boldSystemFontOfSize:13.0];
    badgeLabel.textAlignment = NSTextAlignmentCenter;
    [badgeView addSubview:badgeLabel];

    UILabel *titleLabel = [[UILabel alloc] init];
    titleLabel.translatesAutoresizingMaskIntoConstraints = NO;
    titleLabel.text = @"Opuix Gallery iOS";
    titleLabel.textColor = inkPrimary;
    UIFont *serifFont = [UIFont fontWithName:@"Georgia-Bold" size:28.0];
    titleLabel.font = serifFont ? serifFont : [UIFont boldSystemFontOfSize:28.0];
    titleLabel.textAlignment = NSTextAlignmentCenter;
    [self.view addSubview:titleLabel];

    NSDictionary *info = [[NSBundle mainBundle] infoDictionary];
    NSString *shortVer = info[@"CFBundleShortVersionString"];
    NSString *buildVer = info[@"CFBundleVersion"];
    if (![shortVer isKindOfClass:[NSString class]] || shortVer.length == 0) {
        shortVer = @"0.1.5";
    }
    if (![buildVer isKindOfClass:[NSString class]] || buildVer.length == 0) {
        buildVer = @"6";
    }

    UILabel *versionLabel = [[UILabel alloc] init];
    versionLabel.translatesAutoresizingMaskIntoConstraints = NO;
    versionLabel.text = [NSString stringWithFormat:@"v%@ (%@)", shortVer, buildVer];
    versionLabel.textColor = inkSecondary;
    UIFont *monoVerFont = [UIFont fontWithName:@"Menlo-Regular" size:15.0];
    versionLabel.font = monoVerFont ? monoVerFont : [UIFont systemFontOfSize:15.0 weight:UIFontWeightMedium];
    versionLabel.textAlignment = NSTextAlignmentCenter;
    [self.view addSubview:versionLabel];

    // White verification card anchored below the centered button.
    UIView *cardView = [[UIView alloc] init];
    cardView.translatesAutoresizingMaskIntoConstraints = NO;
    cardView.backgroundColor = [UIColor whiteColor];
    cardView.layer.cornerRadius = 12.0;
    cardView.layer.borderWidth = 1.0;
    cardView.layer.borderColor = hairline.CGColor;
    [self.view addSubview:cardView];

    UILabel *statusLabel = [[UILabel alloc] init];
    statusLabel.translatesAutoresizingMaskIntoConstraints = NO;
    statusLabel.text = _verificationStatus;
    statusLabel.textColor = inkBody;
    UIFont *monoStatusFont = [UIFont fontWithName:@"Menlo-Regular" size:13.0];
    statusLabel.font = monoStatusFont ? monoStatusFont : [UIFont systemFontOfSize:13.0];
    statusLabel.textAlignment = NSTextAlignmentCenter;
    statusLabel.numberOfLines = 0;
    [cardView addSubview:statusLabel];

    [NSLayoutConstraint activateConstraints:@[
        // Centered tap button
        [_tapButton.centerXAnchor constraintEqualToAnchor:self.view.centerXAnchor],
        [_tapButton.centerYAnchor constraintEqualToAnchor:self.view.centerYAnchor],
        [_tapButton.widthAnchor constraintGreaterThanOrEqualToConstant:240.0],
        [_tapButton.heightAnchor constraintEqualToConstant:56.0],

        // Version above button
        [versionLabel.bottomAnchor constraintEqualToAnchor:_tapButton.topAnchor constant:-28.0],
        [versionLabel.centerXAnchor constraintEqualToAnchor:self.view.centerXAnchor],
        [versionLabel.leadingAnchor constraintGreaterThanOrEqualToAnchor:self.view.leadingAnchor constant:24.0],
        [versionLabel.trailingAnchor constraintLessThanOrEqualToAnchor:self.view.trailingAnchor constant:-24.0],

        // Title above version
        [titleLabel.bottomAnchor constraintEqualToAnchor:versionLabel.topAnchor constant:-12.0],
        [titleLabel.centerXAnchor constraintEqualToAnchor:self.view.centerXAnchor],
        [titleLabel.leadingAnchor constraintGreaterThanOrEqualToAnchor:self.view.leadingAnchor constant:24.0],
        [titleLabel.trailingAnchor constraintLessThanOrEqualToAnchor:self.view.trailingAnchor constant:-24.0],

        // Badge above title
        [badgeView.bottomAnchor constraintEqualToAnchor:titleLabel.topAnchor constant:-16.0],
        [badgeView.centerXAnchor constraintEqualToAnchor:self.view.centerXAnchor],
        [badgeLabel.topAnchor constraintEqualToAnchor:badgeView.topAnchor constant:6.0],
        [badgeLabel.bottomAnchor constraintEqualToAnchor:badgeView.bottomAnchor constant:-6.0],
        [badgeLabel.leadingAnchor constraintEqualToAnchor:badgeView.leadingAnchor constant:16.0],
        [badgeLabel.trailingAnchor constraintEqualToAnchor:badgeView.trailingAnchor constant:-16.0],

        // Status card below button
        [cardView.topAnchor constraintEqualToAnchor:_tapButton.bottomAnchor constant:28.0],
        [cardView.centerXAnchor constraintEqualToAnchor:self.view.centerXAnchor],
        [cardView.leadingAnchor constraintGreaterThanOrEqualToAnchor:self.view.leadingAnchor constant:24.0],
        [cardView.trailingAnchor constraintLessThanOrEqualToAnchor:self.view.trailingAnchor constant:-24.0],
        [statusLabel.topAnchor constraintEqualToAnchor:cardView.topAnchor constant:14.0],
        [statusLabel.bottomAnchor constraintEqualToAnchor:cardView.bottomAnchor constant:-14.0],
        [statusLabel.leadingAnchor constraintEqualToAnchor:cardView.leadingAnchor constant:16.0],
        [statusLabel.trailingAnchor constraintEqualToAnchor:cardView.trailingAnchor constant:-16.0],
    ]];
}

- (void)handleVerifyTap:(id)sender {
    (void)sender;
    _tapCount += 1;
    NSString *title = [NSString stringWithFormat:@"Verify Tap (%ld)", (long)_tapCount];
    [_tapButton setTitle:title forState:UIControlStateNormal];
    if (_tapCount % 2 == 1) {
        _tapButton.backgroundColor = [UIColor colorWithRed:0.180 green:0.420 blue:0.320 alpha:1.0];
    } else {
        _tapButton.backgroundColor = [UIColor colorWithRed:0.561 green:0.290 blue:0.298 alpha:1.0];
    }
    NSLog(@"OPUIX_IOS_TAP: count=%ld", (long)_tapCount);
    fprintf(stderr, "OPUIX_IOS_TAP: count=%ld\n", (long)_tapCount);
    fflush(stderr);
}

@end

static UIViewController *OpuixCreateRootViewController(void) {
    id<MTLDevice> metalDevice = MTLCreateSystemDefaultDevice();
    if (metalDevice != nil) {
        return [[OpuixIosBridge shared] createMainViewController];
    }
    NSString *status = [[OpuixIosBridge shared] verifyRuntimeAndFonts];
    NSLog(@"OPUIX_IOS_VERIFY: %@", status);
    fprintf(stderr, "OPUIX_IOS_VERIFY: %s\n", status.UTF8String);
    fflush(stderr);
    if (![status hasPrefix:@"OK|"]) {
        abort();
    }
    return [[OpuixHeadlessViewController alloc] initWithStatus:status];
}

@interface OpuixSceneDelegate : UIResponder <UIWindowSceneDelegate>
@property (strong, nonatomic) UIWindow *window;
@end

@implementation OpuixSceneDelegate

- (void)scene:(UIScene *)scene
    willConnectToSession:(UISceneSession *)session
                 options:(UISceneConnectionOptions *)connectionOptions {
    (void)session;
    (void)connectionOptions;
    if (![scene isKindOfClass:[UIWindowScene class]]) {
        return;
    }
    UIWindowScene *windowScene = (UIWindowScene *)scene;
    self.window = [[UIWindow alloc] initWithWindowScene:windowScene];
    self.window.rootViewController = OpuixCreateRootViewController();
    [self.window makeKeyAndVisible];
}

@end

@interface OpuixAppDelegate : UIResponder <UIApplicationDelegate>
@end

@implementation OpuixAppDelegate

- (BOOL)application:(UIApplication *)application didFinishLaunchingWithOptions:(NSDictionary *)launchOptions {
    (void)application;
    (void)launchOptions;
    return YES;
}

- (UISceneConfiguration *)application:(UIApplication *)application
    configurationForConnectingSceneSession:(UISceneSession *)connectingSceneSession
                                 options:(UISceneConnectionOptions *)options {
    (void)application;
    (void)options;
    UISceneConfiguration *config = [[UISceneConfiguration alloc]
        initWithName:@"Default Configuration"
         sessionRole:connectingSceneSession.role];
    config.delegateClass = [OpuixSceneDelegate class];
    return config;
}

@end

int main(int argc, char *argv[]) {
    @autoreleasepool {
        return UIApplicationMain(argc, argv, nil, NSStringFromClass([OpuixAppDelegate class]));
    }
}
