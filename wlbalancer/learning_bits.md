Do NOT open a project from a symlink. Otherwise the IDE may struggle finding tests.
Do not try to catch and interpret Database's exceptions. Handle them manually on services.
The jwt secret is used to create the signature using the payload and header. When a jwt gets to the server you check that the signature is the right one for that body + jwt secret.