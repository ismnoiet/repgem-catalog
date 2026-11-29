require "json"

# The version comes from item.json, the single source (the mirror sync tags the repo with the same value).
version = JSON.parse(File.read(File.join(__dir__, "item.json")))["version"]

Pod::Spec.new do |s|
  s.name         = "TabStack"
  s.version      = version
  s.summary      = "A stack of tabs at the bottom that spring open into full cards. Any header, any content."
  s.homepage     = "https://github.com/ismnoiet/repgem-catalog/tree/main/packages/ios/tab-stack-ios"
  s.license      = { :type => "MIT", :file => "LICENSE" }
  s.author       = { "ismnoiet" => "ismnoiet@users.noreply.github.com" }

  # SwiftUI drag and spring animations, onChange(of:) without a parameter: iOS 17+
  s.platform     = :ios, "17.0"
  s.swift_version = "5.9"

  s.source       = {
    :git => "https://github.com/ismnoiet/tab-stack-ios.git",
    :tag => "#{s.version}"
  }

  s.source_files = "Sources/TabStack/**/*.swift"
  s.frameworks   = "SwiftUI"
end
