package com.packageimport.backend.source;

import com.packageimport.backend.dto.SourceRequest;
import com.packageimport.backend.model.ResolvedPackageFile;

public interface PackageSourceAdapter {

    boolean supports(String sourceType);

    ResolvedPackageFile resolvePackage(SourceRequest sourceRequest);
}
