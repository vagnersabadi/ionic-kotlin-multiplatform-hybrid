import Foundation
import Capacitor
import UIKit

@objc(KMPRouter)
public class KMPRouter: CAPPlugin {

    @objc func navigateTo(_ call: CAPPluginCall) {
        let route = call.getString("route") ?? "/"
        let params = call.getObject("params") ?? [:]

        DispatchQueue.main.async {
            let vc = KMPRouterViewController()
            vc.onGoBack = { data in
                call.resolve(["completed": true, "data": data])
            }
            let root = UIApplication.shared.keyWindow?.rootViewController
            root?.present(vc, animated: true, completion: nil)
        }
    }
}
