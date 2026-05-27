import UIKit

class KMPRouterViewController: UIViewController {

    var onGoBack: ((_ data: [String: Any]) -> Void)?

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .systemBackground

        let label = UILabel()
        label.text = "Tela KMP (iOS placeholder) 🚀"
        label.textAlignment = .center
        label.translatesAutoresizingMaskIntoConstraints = false

        let button = UIButton(type: .system)
        button.setTitle("Voltar para Ionic", for: .normal)
        button.translatesAutoresizingMaskIntoConstraints = false
        button.addTarget(self, action: #selector(goBackTapped), for: .touchUpInside)

        view.addSubview(label)
        view.addSubview(button)

        NSLayoutConstraint.activate([
            label.centerXAnchor.constraint(equalTo: view.centerXAnchor),
            label.centerYAnchor.constraint(equalTo: view.centerYAnchor, constant: -20),
            button.centerXAnchor.constraint(equalTo: view.centerXAnchor),
            button.topAnchor.constraint(equalTo: label.bottomAnchor, constant: 20)
        ])
    }

    @objc func goBackTapped() {
        let data: [String: Any] = ["message": "Hello from KMP (iOS)", "timestamp": Date().timeIntervalSince1970]
        dismiss(animated: true) {
            self.onGoBack?(data)
        }
    }
}
