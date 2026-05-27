import UIKit

class KMPRouterViewController: UIViewController {

    private let route: String
    private let params: [String: Any]

    var onGoBack: ((_ data: [String: Any]) -> Void)?

    init(route: String, params: [String: Any]) {
        self.route = route
        self.params = params
        super.init(nibName: nil, bundle: nil)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .systemBackground

        let titleLabel = UILabel()
        titleLabel.text = "Tela KMP (iOS) 🚀"
        titleLabel.textAlignment = .center
        titleLabel.font = .preferredFont(forTextStyle: .title2)
        titleLabel.translatesAutoresizingMaskIntoConstraints = false

        let detailsLabel = UILabel()
        detailsLabel.numberOfLines = 0
        detailsLabel.textAlignment = .center
        detailsLabel.text = "Rota: \(route)\nParams: \(params)"
        detailsLabel.translatesAutoresizingMaskIntoConstraints = false

        let button = UIButton(type: .system)
        button.setTitle("Voltar para Ionic", for: .normal)
        button.translatesAutoresizingMaskIntoConstraints = false
        button.addTarget(self, action: #selector(goBackTapped), for: .touchUpInside)

        view.addSubview(titleLabel)
        view.addSubview(detailsLabel)
        view.addSubview(button)

        NSLayoutConstraint.activate([
            titleLabel.centerXAnchor.constraint(equalTo: view.centerXAnchor),
            titleLabel.centerYAnchor.constraint(equalTo: view.centerYAnchor, constant: -44),
            detailsLabel.centerXAnchor.constraint(equalTo: view.centerXAnchor),
            detailsLabel.topAnchor.constraint(equalTo: titleLabel.bottomAnchor, constant: 12),
            detailsLabel.leadingAnchor.constraint(greaterThanOrEqualTo: view.leadingAnchor, constant: 24),
            detailsLabel.trailingAnchor.constraint(lessThanOrEqualTo: view.trailingAnchor, constant: -24),
            button.centerXAnchor.constraint(equalTo: view.centerXAnchor),
            button.topAnchor.constraint(equalTo: detailsLabel.bottomAnchor, constant: 20)
        ])
    }

    @objc func goBackTapped() {
        let data: [String: Any] = [
            "message": "Hello from KMP (iOS)",
            "route": route,
            "params": params,
            "timestamp": Date().timeIntervalSince1970
        ]
        dismiss(animated: true) {
            self.onGoBack?(data)
        }
    }
}