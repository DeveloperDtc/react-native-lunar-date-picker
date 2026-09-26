import UIKit

/// Owns the selected-date header shown above the calendar.
final class PickerSelectionHeaderView: UIView {
  private let config: PickerConfig.PickerController
  private let gradientLayer = CAGradientLayer()
  private let departTitleLabel = UILabel()
  private let departDateLabel = UILabel()
  private let returnTitleLabel = UILabel()
  private let returnDateLabel = UILabel()
  private let divider = UIView()
  private let leftDecorImageView = UIImageView()
  private let rightDecorImageView = UIImageView()

  init(config: PickerConfig.PickerController) {
    self.config = config
    super.init(frame: .zero)
    configureView()
  }

  @available(*, unavailable)
  required init?(coder: NSCoder) {
    fatalError("init(coder:) has not been implemented")
  }

  override func layoutSubviews() {
    super.layoutSubviews()
    gradientLayer.frame = bounds
  }

  func setFromImage(_ image: UIImage) {
    leftDecorImageView.image = image
  }

  func setToImage(_ image: UIImage) {
    rightDecorImageView.image = image
  }

  func update(range: PickerRange?, calendar: Calendar) {
    let formatter = DateFormatter()
    formatter.locale = calendar.locale
    formatter.timeZone = calendar.timeZone
    formatter.dateFormat = "EEEE, dd MMMM yyyy"

    let defaultText = config.notSelectedText ?? "Chưa chọn"
    departDateLabel.text = range.map { formatter.string(from: $0.fromDate) } ?? defaultText

    guard !config.isSingleMode else { return }
    if let toDate = range?.toDate {
      returnDateLabel.text = formatter.string(from: toDate)
    } else {
      returnDateLabel.text = defaultText
    }
  }

  private func configureView() {
    translatesAutoresizingMaskIntoConstraints = false
    layer.masksToBounds = true
    gradientLayer.startPoint = CGPoint(x: 0, y: 0)
    gradientLayer.endPoint = CGPoint(x: 1, y: 0)
    gradientLayer.colors = config.confirmGradientColors?.map { $0.toUIColor().cgColor }
    layer.insertSublayer(gradientLayer, at: 0)

    [departTitleLabel, departDateLabel, leftDecorImageView].forEach(addSubview)
    configure(label: departTitleLabel, text: config.fromText ?? "Ngày đi", size: Constants.FontSize.headerLabelSmall, weight: .regular, color: .white)
    configure(label: departDateLabel, text: config.notSelectedText ?? "Chưa chọn", size: Constants.FontSize.headerLabelMedium, weight: .semibold, color: config.secondaryTextColor.toUIColor())
    configure(imageView: leftDecorImageView, imageName: "calendar_from")

    if !config.isSingleMode {
      [divider, returnTitleLabel, returnDateLabel, rightDecorImageView].forEach(addSubview)
      divider.translatesAutoresizingMaskIntoConstraints = false
      divider.backgroundColor = UIColor(white: 1, alpha: 0.4)
      configure(label: returnTitleLabel, text: config.toText ?? "Ngày về", size: Constants.FontSize.headerLabelSmall, weight: .regular, color: .white)
      configure(label: returnDateLabel, text: config.notSelectedText ?? "Chưa chọn", size: Constants.FontSize.headerLabelMedium, weight: .semibold, color: config.secondaryTextColor.toUIColor())
      configure(imageView: rightDecorImageView, imageName: "calendar_to")
    }

    configureConstraints()
  }

  private func configure(
    label: UILabel,
    text: String,
    size: CGFloat,
    weight: UIFont.Weight,
    color: UIColor
  ) {
    label.translatesAutoresizingMaskIntoConstraints = false
    label.text = text
    label.font = UIFont.systemFont(ofSize: size, weight: weight)
    label.textColor = color
  }

  private func configure(imageView: UIImageView, imageName: String) {
    imageView.image = UIImage(named: imageName)
    imageView.translatesAutoresizingMaskIntoConstraints = false
    imageView.contentMode = .scaleAspectFit
  }

  private func configureConstraints() {
    let verticalPadding = Constants.Layout.topHeaderVerticalPadding
    var constraints: [NSLayoutConstraint] = [
      departTitleLabel.topAnchor.constraint(equalTo: topAnchor, constant: verticalPadding),
      departDateLabel.topAnchor.constraint(equalTo: departTitleLabel.bottomAnchor, constant: verticalPadding),
      departDateLabel.bottomAnchor.constraint(equalTo: bottomAnchor, constant: -verticalPadding),
      leftDecorImageView.leftAnchor.constraint(equalTo: leftAnchor),
      leftDecorImageView.topAnchor.constraint(equalTo: topAnchor),
      leftDecorImageView.widthAnchor.constraint(equalToConstant: 40),
      leftDecorImageView.heightAnchor.constraint(equalToConstant: 40),
    ]

    if config.isSingleMode {
      constraints += [
        departTitleLabel.centerXAnchor.constraint(equalTo: centerXAnchor),
        departDateLabel.centerXAnchor.constraint(equalTo: centerXAnchor),
      ]
    } else {
      let leftGuide = UILayoutGuide()
      let rightGuide = UILayoutGuide()
      addLayoutGuide(leftGuide)
      addLayoutGuide(rightGuide)
      constraints += [
        leftGuide.leadingAnchor.constraint(equalTo: leadingAnchor),
        leftGuide.trailingAnchor.constraint(equalTo: divider.leadingAnchor),
        leftGuide.topAnchor.constraint(equalTo: topAnchor),
        leftGuide.bottomAnchor.constraint(equalTo: bottomAnchor),
        rightGuide.leadingAnchor.constraint(equalTo: divider.trailingAnchor),
        rightGuide.trailingAnchor.constraint(equalTo: trailingAnchor),
        rightGuide.topAnchor.constraint(equalTo: topAnchor),
        rightGuide.bottomAnchor.constraint(equalTo: bottomAnchor),
        departTitleLabel.centerXAnchor.constraint(equalTo: leftGuide.centerXAnchor),
        departDateLabel.centerXAnchor.constraint(equalTo: leftGuide.centerXAnchor),
        divider.centerXAnchor.constraint(equalTo: centerXAnchor),
        divider.topAnchor.constraint(equalTo: topAnchor, constant: verticalPadding),
        divider.bottomAnchor.constraint(equalTo: bottomAnchor, constant: -verticalPadding),
        divider.widthAnchor.constraint(equalToConstant: Constants.Layout.topHeaderDividerThickness),
        returnTitleLabel.topAnchor.constraint(equalTo: topAnchor, constant: verticalPadding),
        returnTitleLabel.centerXAnchor.constraint(equalTo: rightGuide.centerXAnchor),
        returnDateLabel.topAnchor.constraint(equalTo: returnTitleLabel.bottomAnchor, constant: verticalPadding),
        returnDateLabel.centerXAnchor.constraint(equalTo: rightGuide.centerXAnchor),
        returnDateLabel.bottomAnchor.constraint(equalTo: bottomAnchor, constant: -verticalPadding),
        rightDecorImageView.rightAnchor.constraint(equalTo: rightAnchor),
        rightDecorImageView.topAnchor.constraint(equalTo: topAnchor),
        rightDecorImageView.widthAnchor.constraint(equalToConstant: 40),
        rightDecorImageView.heightAnchor.constraint(equalToConstant: 40),
      ]
    }

    NSLayoutConstraint.activate(constraints)
  }
}
