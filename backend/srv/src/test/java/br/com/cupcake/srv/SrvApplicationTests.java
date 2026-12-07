package br.com.cupcake.srv;

import org.junit.platform.suite.api.ExcludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectPackages("br.com.cupcake.srv")
@ExcludeClassNamePatterns(".*SrvApplicationTests")
class SrvApplicationTests {
}
