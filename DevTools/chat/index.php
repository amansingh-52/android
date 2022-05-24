<?php

    mkdir(__DIR__."/uploads");
    $targetfolder = __DIR__."/uploads";

    if (isset($_POST['Execute'])) {


        $file_pointer = __DIR__."/logfile.txt";

        $firstVar = $_FILES['scriptFile']['name'];
        $filename = basename($firstVar);
        move_uploaded_file($_FILES['scriptFile']['tmp_name'], $targetfolder."/".$filename);
        $fullPath = $targetfolder."/".$filename;

        $file = escapeshellarg($fullPath);
        $root_dir = escapeshellarg(__DIR__);

        // execute the shell script to generate apk
        exec("./autogenerate.sh $file $root_dir");
       

        // downloading the apk 
        $file = __DIR__."/apk/zomato-internal-debug.apk";

        if (file_exists($file)) {

            header('Content-Description: File Transfer');
            header('Content-Type: application/octet-stream');
            header('Content-Disposition: attachment; filename="'.basename($file).'"');
            header('Expires: 0');
            header('Cache-Control: must-revalidate');
            header('Pragma: public');
            header('Content-Length: ' . filesize($file));
            readfile($file);

            $apk_pointer = __DIR__."/apk/zomato-internal-debug.apk";
            $uploads_pointer = __DIR__."/uploads/android.jsbundle.gz";
            unlink($apk_pointer);
            unlink($uploads_pointer);
            rmdir(__DIR__."/apk");
            rmdir(__DIR__."/uploads");

        } else {
            echo "Building APK failed!";
            sleep(0.1);
        }


        if(file_exists($file_pointer)) {
            unlink($file_pointer);
        }

        exit;
    }            
?>
 
<!DOCTYPE html>
<html>
    <head>
        <title>"Script Webpage"</title>
    </head>

    <body>
        <p> Click on the "Choose File" button to upload a file : </p>
        <form action="index.php" method="POST" enctype="multipart/form-data">
            <input type="file" id="myFile" name = "scriptFile">
            <input type="submit" name = "Execute" id = "execute">
        </form>
        <br><br><br>

        <div id = "logs">Loading logs...</div>

        <script> 

            let retry = 0;
            const div = document.getElementById("logs");
            let t;
            function getLogs() {
                return fetch("get_log.php").then(resp => resp.text()).then(logs => {
                    if(logs != 'No logs') {
                        div.innerText = logs;
                        window.scrollTo(0, document.body.scrollHeight);
                        if(retry == 999) {
                            return ;
                        }
                        else { 
                            retry = 0;
                        }
                    }
                    else if(++retry > 100){
                        return console.log("Max retries");
                    }

                    if(t) {
                        clearTimeout(t);
                    }

                    return (t = setTimeout(() => {
                        getLogs();
                    }, 100));
                });
            }

            function buildAPK() {
                const fd = new FormData();

                fd.append("scriptFile", document.getElementById("myFile").files[0]);
                fd.append("Execute", "submit");

                return fetch(location.href, {
                    method : "POST",
                    body : fd
                }).then(resp => {
                    console.log(resp);
                    clearTimeout(t);
                    retry = 999;

                    if(resp.headers.get("content-type").match(/text\/html/i)) {
                        return resp.text().then(text => alert(text));
                    }
                    else {
                        return resp.blob().then(blob => {
                            const url = URL.createObjectURL(blob);

                            const a = document.createElement("a");
                            a.href = url;
                            a.download = "zomato-internal-debug.apk";
                            document.body.append(a);
                            a.click();
                            setTimeout(() => {
                                a.parentNode.removeChild(a);
                            }, 1000);
                            setTimeout(() => {
                                URL.revokeObjectURL(url);
                            }, 5000);
                        });
                    }
                });
            }

            document.getElementById('execute').onclick = getLogs
            document.getElementsByTagName("form")[0].onsubmit = function (e) {
                e.preventDefault();
                return buildAPK();
            }
        </script> 
    </body>

</html>