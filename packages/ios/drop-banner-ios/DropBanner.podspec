require "json"

# The version comes from item.json, the single source (the mirror sync tags the repo with the same value).
version = JSON.parse(File.read(File.join(__dir__, "item.json")))["version"]

Pod::Spec.new do |s|
  s.name         = "DropBanner"
  s.version      = version
  s.summary      = "A fluid banner that slides down from the top of the screen, pushing your screen down or floating over it as a card."
  s.homepage     = "https://github.com/ismnoiet/repgem-catalog/tree/main/packages/ios/drop-banner-ios"
  s.license      = { :type => "MIT", :file => "LICENSE" }
  s.author       = { "ismnoiet" => "ismnoiet@users.noreply.github.com" }

  # SwiftUI safeAreaInset, onChange(of:) with two parameters, animation completions: iOS 17+
  s.platform     = :ios, "17.0"
  s.swift_version = "5.9"

  s.source       = {
    :git => "https://github.com/ismnoiet/drop-banner-ios.git",
    :tag => "#{s.version}"
  }

  s.source_files = "Sources/DropBanner/**/*.swift"
  s.frameworks   = "SwiftUI"
end
