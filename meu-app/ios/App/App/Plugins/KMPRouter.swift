import Foundation
import Capacitor
import UIKit

@objc(KMPRouterPlugin)
public class KMPRouterPlugin: CAPPlugin, CAPBridgedPlugin {

    public let identifier = "KMPRouterPlugin"
    public let jsName = "KMPRouter"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "navigateTo", returnType: CAPPluginReturnPromise)
    ]

    @objc public func navigateTo(_ call: CAPPluginCall) {
        let route = call.getString("route") ?? "/"
        let params = call.getObject("params") ?? [:]

        DispatchQueue.main.async {
            let vc = KMPRouterViewController(route: route, params: params)
            vc.onGoBack = { data in
                call.resolve(["completed": true, "data": data])
            }

            guard let root = UIApplication.shared.connectedScenes
                .compactMap({ $0 as? UIWindowScene })
                .flatMap({ $0.windows })
                .first(where: { $0.isKeyWindow })?
                .rootViewController else {
                call.reject("Unable to find a root view controller to present KMPRouterViewController")
                return
            }

            root.present(vc, animated: true, completion: nil)
        }
    }
}