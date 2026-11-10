import UIKit

/// Owns the picker confirm action and its visual state.
final class PickerActionBarView: UIView {
  private let confirmButton = UIButton(type: .system)
  private let gradientLayer = CAGradientLayer()
  private let onConfirm: () -> Void

  init(config: PickerConfig.PickerController, onConfirm: @escaping () -> Void) {
    self.onConfirm = onConfirm
    super.init(frame: .zero)
    configureView(config: config)
  }

  @available(*, unavailable)
  required init?(coder: NSCoder) {
    fatalError("init(coder:) has not been implemented")
  }

  override func layoutSubviews() {
    super.layoutSubviews()
    gradientLayer.frame = confirmButton.bounds
    gradientLayer.cornerRadius = confirmButton.layer.cornerRadius
    gradientLayer.masksToBounds = true
  }

  func setEnabled(_ enabled: Bool) {
    confirmButton.isEnabled = enabled
    confirmButton.alpha = enabled ? 1.0 : 0.7
  }

  private func configureView(config: PickerConfig.PickerController) {
    translatesAutoresizingMaskIntoConstraints = false
    backgroundColor = config.backgroundColor.toUIColor()

    let topBorder = UIView()
    topBorder.translatesAutoresizingMaskIntoConstraints = false
    topBorder.backgroundColor = config.borderColor.toUIColor()
    addSubview(topBorder)

    confirmButton.translatesAutoresizingMaskIntoConstraints = false
    var buttonConfiguration = UIButton.Configuration.plain()
    var title = AttributedString(config.submitText)
    title.font = UIFont.systemFont(ofSize: Constants.FontSize.confirmButtonTitle, weight: .semibold)
    title.uiKit.foregroundColor = UIColor.white
    buttonConfiguration.attributedTitle = title
    buttonConfiguration.contentInsets = NSDirectionalEdgeInsets(
      top: Constants.Layout.confirmButtonVerticalPadding,
      leading: 0,
      bottom: Constants.Layout.confirmButtonVerticalPadding,
      trailing: 0
    )
    buttonConfiguration.baseForegroundColor = .white
    confirmButton.configuration = buttonConfiguration
    confirmButton.layer.cornerRadius = 12
    confirmButton.layer.masksToBounds = true
    confirmButton.isEnabled = false
    confirmButton.alpha = 0.6
    confirmButton.addTarget(self, action: #selector(confirmTapped), for: .touchUpInside)
    addSubview(confirmButton)

    gradientLayer.startPoint = CGPoint(x: 0, y: 0)
    gradientLayer.endPoint = CGPoint(x: 1, y: 0)
    gradientLayer.colors = config.confirmGradientColors?.map { $0.toUIColor().cgColor }
    confirmButton.layer.insertSublayer(gradientLayer, at: 0)

    NSLayoutConstraint.activate([
      topBorder.topAnchor.constraint(equalTo: topAnchor),
      topBorder.leadingAnchor.constraint(equalTo: leadingAnchor),
      topBorder.trailingAnchor.constraint(equalTo: trailingAnchor),
      topBorder.heightAnchor.constraint(equalToConstant: 1),
      confirmButton.leadingAnchor.constraint(
        equalTo: leadingAnchor,
        constant: Constants.Layout.confirmButtonHorizontalMargin
      ),
      confirmButton.trailingAnchor.constraint(
        equalTo: trailingAnchor,
        constant: -Constants.Layout.confirmButtonHorizontalMargin
      ),
      confirmButton.topAnchor.constraint(
        equalTo: topAnchor,
        constant: Constants.Layout.confirmButtonTopMargin
      ),
      confirmButton.bottomAnchor.constraint(
        equalTo: bottomAnchor,
        constant: -Constants.Layout.confirmButtonBottomMargin
      ),
    ])
  }

  @objc private func confirmTapped() {
    onConfirm()
  }
}
