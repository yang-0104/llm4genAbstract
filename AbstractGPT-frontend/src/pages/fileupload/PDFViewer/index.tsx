import { useState, useRef, useEffect } from 'react';
import { Document, Page } from 'react-pdf';
import { pdfjs } from 'react-pdf';
import 'react-pdf/dist/esm/Page/AnnotationLayer.css';
import 'react-pdf/dist/esm/Page/TextLayer.css';
import { FiChevronLeft, FiChevronRight, FiZoomIn, FiZoomOut, FiDownload, FiRotateCw, FiBook, FiX, FiChevronDown } from 'react-icons/fi';
import './PdfViewer.css';

pdfjs.GlobalWorkerOptions.workerSrc = new URL(
    'pdfjs-dist/build/pdf.worker.min.mjs',
    import.meta.url,
).toString();

interface PdfViewerProps {
    file: string | File | null;  // 支持字符串路径、File对象或null
    className?: string;          // 可选的自定义类名
}

interface Bookmark {
    title: string;
    pageNumber: number;
    items?: Bookmark[];
}

function PdfViewer({ file, className = '' }: PdfViewerProps) {
    const [numPages, setNumPages] = useState<number | null>(null);
    const [pageNumber, setPageNumber] = useState<number>(1);
    const [scale, setScale] = useState<number>(1.0);
    const [rotation, setRotation] = useState<number>(0);
    const [isLoading, setIsLoading] = useState<boolean>(true);
    const [error, setError] = useState<string | null>(null);
    const pdfWrapper = useRef<HTMLDivElement>(null);
    const [bookmarks, setBookmarks] = useState<Bookmark[]>([]);
    const [showToc, setShowToc] = useState(true);

    function onDocumentLoadSuccess({ numPages }: { numPages: number }): void {
        setNumPages(numPages);
        setIsLoading(false);
    }

    function onDocumentLoadError(error: Error): void {
        console.error('PDF加载失败:', error);
        setError('无法加载PDF文件，请检查文件路径或格式');
        setIsLoading(false);
    }

    function goToPrevPage() {
        setPageNumber(prev => Math.max(prev - 1, 1));
    }

    function goToNextPage() {
        if (numPages) {
            setPageNumber(prev => Math.min(prev + 1, numPages));
        }
    }

    function zoomIn() {
        setScale(prev => Math.min(prev + 0.25, 3.0));
    }

    function zoomOut() {
        setScale(prev => Math.max(prev - 0.25, 0.5));
    }

    function rotate() {
        setRotation(prev => (prev + 90) % 360);
    }

    function downloadPdf() {
        if (typeof file === 'string') {
            const link = document.createElement('a');
            link.href = file;
            link.download = file.split('/').pop() || 'document.pdf';
            link.click();
        }
    }

    function goToPage(e: React.FormEvent) {
        e.preventDefault();
        const input = e.currentTarget.querySelector('input') as HTMLInputElement;
        const newPage = parseInt(input.value, 10);
        if (!isNaN(newPage) && numPages) {
            setPageNumber(Math.max(1, Math.min(newPage, numPages)));
        }
    }

    // 渲染目录项
    const renderBookmarks = (items: Bookmark[], level = 0) => {
        return (
            <ul style={{
                paddingLeft: level > 0 ? '20px' : '0',
                listStyle: 'none',
                margin: '5px 0'
            }}>
                {items.map((item, index) => (
                    <li key={index}>
                        <div
                            onClick={() => setPageNumber(item.pageNumber)}
                            style={{
                                cursor: 'pointer',
                                padding: '5px 10px',
                                borderRadius: '4px',
                                display: 'flex',
                                alignItems: 'center',
                                backgroundColor: pageNumber === item.pageNumber ? '#e3f2fd' : 'transparent',
                                '&:hover': {
                                    backgroundColor: '#f5f5f5'
                                }
                            }}
                        >
                            {item.items ? (
                                <span style={{ marginRight: '8px' }}>
                                    {level === 0 ? <FiChevronDown size={14} /> : null}
                                </span>
                            ) : null}
                            <span style={{
                                fontSize: level === 0 ? '1em' : '0.9em',
                                fontWeight: level === 0 ? '500' : '400'
                            }}>
                                {item.title}
                            </span>
                        </div>
                        {item.items && renderBookmarks(item.items, level + 1)}
                    </li>
                ))}
            </ul>
        );
    };

    // 加载PDF时提取目录
    useEffect(() => {
        if (!file) return;

        const loadBookmarks = async () => {
            try {
                const loadingTask = pdfjs.getDocument(
                    typeof file === 'string' ? file : URL.createObjectURL(file)
                );
                const pdf = await loadingTask.promise;
                const outlines = await pdf.getOutline();

                if (outlines) {
                    const parseOutline = (items: any[]): Bookmark[] => {
                        return items.map(item => ({
                            title: item.title,
                            pageNumber: item.dest?.[0]?.num || 1,
                            items: item.items ? parseOutline(item.items) : undefined
                        }));
                    };

                    setBookmarks(parseOutline(outlines));
                }
            } catch (error) {
                console.error('Failed to load bookmarks:', error);
            }
        };

        loadBookmarks();
    }, [file]);

    

    return (
        <div className={`pdf-viewer-container ${className}`} ref={pdfWrapper}>
            {isLoading && <div className="loading-indicator">加载中...</div>}
            {error && <div className="error-message">{error}</div>}

            <div className="toolbar">
                <div className="navigation-controls">
                    <button onClick={() => setShowToc(!showToc)} aria-label="目录">
                        <FiBook />
                        <span style={{ marginLeft: '5px' }}>目录</span>
                    </button>
                    <button
                        onClick={goToPrevPage}
                        disabled={pageNumber <= 1}
                        aria-label="上一页"
                    >
                        <FiChevronLeft />
                    </button>

                    <form onSubmit={goToPage} className="page-input-form">
                        <input
                            type="number"
                            min="1"
                            max={numPages || 1}
                            value={pageNumber}
                            onChange={(e) => {
                                const value = parseInt(e.target.value, 10);
                                if (!isNaN(value)) {
                                    setPageNumber(Math.max(1, Math.min(value, numPages || 1)));
                                }
                            }}
                            style={{ color: '#000' }}
                        />
                        <span> / {numPages || '--'}</span>
                    </form>

                    <button
                        onClick={goToNextPage}
                        disabled={pageNumber >= (numPages || 1)}
                        aria-label="下一页"
                    >
                        <FiChevronRight />
                    </button>
                </div>

                <div className="zoom-controls">
                    <button onClick={zoomOut} disabled={scale <= 0.5} aria-label="缩小">
                        <FiZoomOut />
                    </button>
                    <span>{Math.round(scale * 100)}%</span>
                    <button onClick={zoomIn} disabled={scale >= 3.0} aria-label="放大">
                        <FiZoomIn />
                    </button>
                </div>

                <div className="additional-controls">
                    <button onClick={rotate} aria-label="旋转">
                        <FiRotateCw />
                    </button>
                    {typeof file === 'string' && (
                        <button onClick={downloadPdf} aria-label="下载">
                            <FiDownload />
                        </button>
                    )}
                </div>
            </div>

            <div className="pdf-content-wrapper">
                {/* 目录面板 */}
                {showToc && (
                    <div className="toc-panel">
                        <div className="toc-header">
                            <h3>目录</h3>
                            <button onClick={() => setShowToc(false)} aria-label="关闭目录">
                                <FiX />
                            </button>
                        </div>
                        <div className="toc-content">
                            {bookmarks.length > 0 ? (
                                renderBookmarks(bookmarks)
                            ) : (
                                <p>本文档没有目录</p>
                            )}
                        </div>
                    </div>
                )}

                {/* PDF内容区域 */}
                <div className="pdf-content">
                    <Document
                        file={file}
                        onLoadSuccess={onDocumentLoadSuccess}
                        onLoadError={onDocumentLoadError}
                        loading="正在加载PDF..."
                    >
                        <Page
                            pageNumber={pageNumber}
                            scale={scale}
                            rotate={rotation}
                            loading="正在渲染页面..."
                            className="pdf-page"
                            // width={null}
                        />
                    </Document>
                </div>
            </div>
        </div>
    );
}

export default PdfViewer;