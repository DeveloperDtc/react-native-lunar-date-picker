//
//  Created by Duong Nguyen on 20/07/2023.
//

#import <Foundation/Foundation.h>
#import <React/RCTBridgeModule.h>
#import <React/RCTEventEmitter.h>

@interface RCT_EXTERN_MODULE(LunarDatePicker, NSObject)

RCT_EXTERN_METHOD(present:(NSDictionary *)config
                  doneHandler:(RCTResponseSenderBlock)doneHandler
//                    dismissHandler:(RCTResponseSenderBlock)dismissHandler
                  )

@end
