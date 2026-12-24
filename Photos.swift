import AppKit
import CoreImage
let ci = CIContext(options:[.useSoftwareRenderer:true])
let space = CGColorSpace(name:CGColorSpace.sRGB)!
for (i,path) in CommandLine.arguments.dropFirst().enumerated() {
 let src = CIImage(contentsOf:URL(fileURLWithPath:path),options:[.applyOrientationProperty:true])!
 let s = max(3840/src.extent.width,2160/src.extent.height)
 let scaled = src.transformed(by:CGAffineTransform(scaleX:s,y:s))
 let box = CGRect(x:0,y:0,width:3840,height:2160)
 let im = scaled.transformed(by:CGAffineTransform(translationX: -scaled.extent.minX,y:(2160-scaled.extent.height)*0.72-scaled.extent.minY)).cropped(to:box)
 let c = CGContext(data:nil,width:3840,height:2160,bitsPerComponent:8,bytesPerRow:0,space:space,bitmapInfo:CGImageAlphaInfo.premultipliedLast.rawValue)!
 c.draw(ci.createCGImage(im,from:box)!,in:box)
 let rep = NSBitmapImageRep(cgImage:c.makeImage()!)
 try rep.representation(using:.jpeg,properties:[.compressionFactor:0.89])!.write(to:URL(fileURLWithPath:"assets/scene\(i).jpg"))
}
